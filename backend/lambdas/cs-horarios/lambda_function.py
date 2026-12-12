import json
import uuid
from datetime import date, datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Key

db = boto3.resource("dynamodb")
medicos = db.Table("cs_medicos")
especialidades = db.Table("cs_especialidades")
horarios = db.Table("cs_horarios_medico")
citas = db.Table("cs_citas")
notificaciones = db.Table("cs_notificaciones")
LIMA = timezone(timedelta(hours=-5))
DIAS = {1: "Lun", 2: "Mar", 3: "Mié", 4: "Jue", 5: "Vie", 6: "Sáb", 7: "Dom"}


class ErrorApi(Exception):
    pass


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def ahora_iso():
    return datetime.now(LIMA).isoformat(timespec="seconds")


def buscar(medico_id, prefijo):
    return horarios.query(KeyConditionExpression=Key("medico_id").eq(medico_id) & Key("horario_id").begins_with(prefijo))["Items"]


def formato_turno(t):
    return {"id": f"{t['dia_semana']}-{t['hora_inicio']}", "dia_semana": t["dia_semana"], "dia_nombre": DIAS[int(t["dia_semana"])],
            "hora_inicio": t["hora_inicio"], "hora_fin": t["hora_fin"], "modalidad": t["modalidad"],
            "duracion_minutos": t["duracion_minutos"], "consultorio": t.get("consultorio")}


def actualizar_resumen(medico_id):
    turnos = buscar(medico_id, "TURNO#")
    dias = sorted({int(t["dia_semana"]) for t in turnos})
    medicos.update_item(Key={"medico_id": medico_id}, UpdateExpression="SET dias_atencion_resumen = :d, modalidades = :m",
                        ExpressionAttributeValues={":d": " - ".join(DIAS[x] for x in dias),
                                                   ":m": sorted({t["modalidad"] for t in turnos})})


def listar(medico_id):
    hoy = datetime.now(LIMA).strftime("%Y-%m-%d")
    turnos = sorted(buscar(medico_id, "TURNO#"), key=lambda t: (t["dia_semana"], t["hora_inicio"]))
    bloqueos = sorted([b for b in buscar(medico_id, "BLOQUEO#") if b["fecha_bloqueada"] >= hoy], key=lambda b: b["fecha_bloqueada"])
    return {"turnos": [formato_turno(t) for t in turnos],
            "bloqueos": [{"id": b["fecha_bloqueada"], "fecha": b["fecha_bloqueada"], "motivo": b["motivo_bloqueo"],
                          "citas_afectadas": b["citas_afectadas"]} for b in bloqueos]}


def crear_turno(medico_id, d):
    faltan = [c for c in ("dia_semana", "hora_inicio", "hora_fin", "modalidad", "duracion_minutos") if not d.get(c)]
    if faltan:
        raise ErrorApi(400, "VALIDACION", "Faltan campos: " + ", ".join(faltan))
    dia, duracion = int(d["dia_semana"]), int(d["duracion_minutos"])
    if dia not in DIAS or duracion not in (20, 30, 45) or d["modalidad"] not in ("PRESENCIAL", "TELECONSULTA"):
        raise ErrorApi(400, "VALIDACION", "Día de 1 a 7, duración de 20, 30 o 45 minutos y modalidad PRESENCIAL o TELECONSULTA")
    inicio, fin = datetime.strptime(d["hora_inicio"], "%H:%M"), datetime.strptime(d["hora_fin"], "%H:%M")
    if fin - inicio < timedelta(minutes=duracion):
        raise ErrorApi(400, "VALIDACION", "La hora de fin debe alcanzar al menos para una cita")
    for t in buscar(medico_id, f"TURNO#{dia}#"):
        if d["hora_inicio"] < t["hora_fin"] and t["hora_inicio"] < d["hora_fin"]:
            raise ErrorApi(409, "CRUCE_HORARIO", f"Se cruza con tu turno de {t['hora_inicio']} a {t['hora_fin']}")

    turno = {"medico_id": medico_id, "horario_id": f"TURNO#{dia}#{d['hora_inicio']}", "tipo_registro": "TURNO_REGULAR",
             "dia_semana": dia, "hora_inicio": d["hora_inicio"], "hora_fin": d["hora_fin"],
             "modalidad": d["modalidad"], "duracion_minutos": duracion}
    if d["modalidad"] == "PRESENCIAL":
        consultorio = d.get("consultorio")
        if not consultorio:
            m = medicos.get_item(Key={"medico_id": medico_id})["Item"]
            esp = especialidades.get_item(Key={"especialidad_id": m["especialidad_id"]}).get("Item", {})
            consultorio = esp.get("consultorio_default", "Por asignar")
        turno["consultorio"] = consultorio
    horarios.put_item(Item=turno)
    actualizar_resumen(medico_id)
    return formato_turno(turno)


def bloquear_fecha(medico_id, d):
    fecha, motivo = d.get("fecha"), d.get("motivo")
    if not fecha or not motivo:
        raise ErrorApi(400, "VALIDACION", "Faltan campos: fecha, motivo")
    if fecha < datetime.now(LIMA).strftime("%Y-%m-%d"):
        raise ErrorApi(400, "VALIDACION", "No puedes bloquear una fecha pasada")
    if horarios.get_item(Key={"medico_id": medico_id, "horario_id": f"BLOQUEO#{fecha}"}).get("Item"):
        raise ErrorApi(409, "FECHA_YA_BLOQUEADA", "Esa fecha ya está bloqueada")

    del_dia = citas.query(IndexName="GSI_MedicoAgenda", KeyConditionExpression=Key("medico_id").eq(medico_id)
                          & Key("fecha_hora_iso").between(f"{fecha}T00:00:00-05:00", f"{fecha}T23:59:59-05:00"))["Items"]
    afectadas = sorted([c for c in del_dia if c["estado"] == "CONFIRMADA"], key=lambda c: c["hora"])
    horarios.put_item(Item={"medico_id": medico_id, "horario_id": f"BLOQUEO#{fecha}", "tipo_registro": "BLOQUEO_FECHA",
                            "fecha_bloqueada": fecha, "motivo_bloqueo": motivo, "citas_afectadas": len(afectadas),
                            "fecha_creacion": ahora_iso()})
    for c in afectadas:
        citas.update_item(Key={"cita_id": c["cita_id"]}, UpdateExpression="SET estado = :e, cancelado_por = :p",
                          ExpressionAttributeValues={":e": "AFECTADA_BLOQUEO", ":p": "MEDICO_BLOQUEO"})
        horarios.delete_item(Key={"medico_id": medico_id, "horario_id": f"CUPO#{fecha}T{c['hora']}"})
        creada = ahora_iso()
        notificaciones.put_item(Item={
            "usuario_id": c["paciente_id"], "notificacion_id": f"{creada}#{uuid.uuid4().hex[:6]}",
            "tipo": "CITA_AFECTADA", "titulo": "Tu cita necesita un nuevo horario",
            "mensaje": f"{c['medico_nombre']} no atenderá el {fecha} ({motivo}). Reprograma tu cita {c['cita_id']} sin costo.",
            "cita_id": c["cita_id"], "enlace_accion": f"reprogramar/{c['cita_id']}", "leido": False, "fecha_creacion_iso": creada})
    return {"id": fecha, "fecha": fecha, "motivo": motivo, "citas_afectadas": len(afectadas),
            "pacientes": [{"cita_id": c["cita_id"], "hora": c["hora"], "paciente_nombre": c["paciente_nombre"]} for c in afectadas]}


def eliminar_turno(medico_id, turno_id):
    dia, hora_inicio = turno_id.split("-")
    t = horarios.get_item(Key={"medico_id": medico_id, "horario_id": f"TURNO#{dia}#{hora_inicio}"}).get("Item")
    if not t:
        raise ErrorApi(404, "NO_ENCONTRADO", "Turno no encontrado")
    futuras = citas.query(IndexName="GSI_MedicoAgenda",
                          KeyConditionExpression=Key("medico_id").eq(medico_id) & Key("fecha_hora_iso").gte(ahora_iso()))["Items"]
    del_turno = [c["cita_id"] for c in futuras if c["estado"] == "CONFIRMADA" and c["modalidad"] == t["modalidad"]
                 and date.fromisoformat(c["fecha"]).isoweekday() == int(dia) and t["hora_inicio"] <= c["hora"] < t["hora_fin"]]
    if del_turno:
        raise ErrorApi(409, "TURNO_CON_CITAS", f"Este turno tiene {len(del_turno)} cita(s) confirmada(s). "
                       "Bloquea esas fechas o espera a que pasen.", {"citas": del_turno})
    horarios.delete_item(Key={"medico_id": medico_id, "horario_id": t["horario_id"]})
    actualizar_resumen(medico_id)
    return {"eliminado": turno_id}


def lambda_handler(event, context):
    usuario = event["requestContext"]["authorizer"]["lambda"]
    ruta = event["routeKey"]
    body = json.loads(event.get("body") or "{}")
    try:
        if usuario["rol"] != "MEDICO":
            raise ErrorApi(403, "SIN_PERMISO", "Esta opción es solo para médicos")
        medico_id = usuario["usuario_id"]
        if ruta == "GET /horarios":
            return respuesta(200, {"success": True, "data": listar(medico_id)})
        if ruta == "DELETE /horarios/{id}":
            return respuesta(200, {"success": True, "data": eliminar_turno(medico_id, event["pathParameters"]["id"])})
        if body.get("tipo") == "TURNO":
            return respuesta(201, {"success": True, "data": crear_turno(medico_id, body)})
        if body.get("tipo") == "BLOQUEO":
            return respuesta(201, {"success": True, "data": bloquear_fecha(medico_id, body)})
        raise ErrorApi(400, "VALIDACION", "El tipo debe ser 'TURNO' o 'BLOQUEO'")
    except ErrorApi as e:
        status, code, message, *data = e.args
        return respuesta(status, {"success": False, "code": code, "message": message, "data": data[0] if data else None})
