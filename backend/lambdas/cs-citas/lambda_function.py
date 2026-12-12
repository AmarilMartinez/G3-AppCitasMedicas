import json
import secrets
import uuid
from datetime import date, datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Key

db = boto3.resource("dynamodb")
pacientes = db.Table("cs_pacientes")
medicos = db.Table("cs_medicos")
especialidades = db.Table("cs_especialidades")
horarios = db.Table("cs_horarios_medico")
citas = db.Table("cs_citas")
atenciones = db.Table("cs_atenciones")
notificaciones = db.Table("cs_notificaciones")
contadores = db.Table("cs_contadores")
LIMA = timezone(timedelta(hours=-5))
TELEFONO_POLICLINICO = "01 555 1234"
ACTIVAS = ("CONFIRMADA", "AFECTADA_BLOQUEO")


class ErrorApi(Exception):
    pass


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def ahora():
    return datetime.now(LIMA)


def ahora_iso():
    return ahora().isoformat(timespec="seconds")


def calcular_edad(fecha_nacimiento):
    n = date.fromisoformat(fecha_nacimiento)
    hoy = ahora().date()
    return hoy.year - n.year - ((hoy.month, hoy.day) < (n.month, n.day))


def con_estado(cita):
    inicio = datetime.fromisoformat(cita["fecha_hora_iso"])
    fin = inicio + timedelta(minutes=int(cita["duracion_minutos"]))
    minutos = int((inicio - ahora()).total_seconds() // 60)
    puede_unirse = (cita["modalidad"] == "TELECONSULTA" and cita["estado"] == "CONFIRMADA"
                    and inicio - timedelta(minutes=10) <= ahora() <= fin)
    return {**cita, "minutos_para_inicio": minutos, "dias_restantes": (inicio.date() - ahora().date()).days,
            "puede_modificar": cita["estado"] == "AFECTADA_BLOQUEO" or (cita["estado"] == "CONFIRMADA" and minutos > 12 * 60),
            "puede_unirse": puede_unirse, "enlace_teleconsulta": cita.get("enlace_teleconsulta") if puede_unirse else None,
            "terminada": ahora() > fin}


def horas_del_turno(turno):
    paso = timedelta(minutes=int(turno["duracion_minutos"]))
    hora = datetime.strptime(turno["hora_inicio"], "%H:%M")
    fin = datetime.strptime(turno["hora_fin"], "%H:%M")
    horas = []
    while hora + paso <= fin:
        horas.append(hora.strftime("%H:%M"))
        hora += paso
    return horas


def buscar_turno(medico_id, modalidad, fecha, hora):
    if f"{fecha}T{hora}:00-05:00" <= ahora_iso():
        raise ErrorApi(409, "HORARIO_NO_DISPONIBLE", "Ese horario ya pasó")
    if horarios.get_item(Key={"medico_id": medico_id, "horario_id": f"BLOQUEO#{fecha}"}).get("Item"):
        raise ErrorApi(409, "FECHA_BLOQUEADA", "El médico no atenderá en esa fecha")
    dia = date.fromisoformat(fecha).isoweekday()
    turnos = horarios.query(KeyConditionExpression=Key("medico_id").eq(medico_id) & Key("horario_id").begins_with(f"TURNO#{dia}#"))["Items"]
    for t in turnos:
        if t["modalidad"] == modalidad and hora in horas_del_turno(t):
            return t
    raise ErrorApi(409, "HORARIO_NO_DISPONIBLE", "Ese horario no está disponible")


def ocupar_cupo(medico_id, fecha, hora, cita_id):
    try:
        horarios.put_item(Item={"medico_id": medico_id, "horario_id": f"CUPO#{fecha}T{hora}", "tipo_registro": "CUPO_OCUPADO",
                                "cita_id": cita_id}, ConditionExpression="attribute_not_exists(horario_id)")
    except horarios.meta.client.exceptions.ConditionalCheckFailedException:
        raise ErrorApi(409, "HORARIO_TOMADO", "Ese horario acaba de ser reservado. Elige otro")


def liberar_cupo(cita):
    horarios.delete_item(Key={"medico_id": cita["medico_id"], "horario_id": f"CUPO#{cita['fecha']}T{cita['hora']}"})


def notificar(usuario_id, tipo, titulo, mensaje, cita_id):
    fecha = ahora_iso()
    notificaciones.put_item(Item={"usuario_id": usuario_id, "notificacion_id": f"{fecha}#{uuid.uuid4().hex[:6]}",
                                  "tipo": tipo, "titulo": titulo, "mensaje": mensaje, "cita_id": cita_id,
                                  "leido": False, "fecha_creacion_iso": fecha})


def citas_del_paciente(paciente_id):
    return citas.query(IndexName="GSI_PacienteCitas", KeyConditionExpression=Key("paciente_id").eq(paciente_id))["Items"]


def reservar(usuario, d):
    faltan = [c for c in ("medico_id", "modalidad", "fecha", "hora") if not d.get(c)]
    if faltan:
        raise ErrorApi(400, "VALIDACION", "Faltan campos: " + ", ".join(faltan))
    uid, fecha, hora = usuario["usuario_id"], d["fecha"], d["hora"]
    medico = medicos.get_item(Key={"medico_id": d["medico_id"]}).get("Item")
    if not medico:
        raise ErrorApi(404, "NO_ENCONTRADO", "Médico no encontrado")
    paciente = pacientes.get_item(Key={"paciente_id": uid})["Item"]
    esp = especialidades.get_item(Key={"especialidad_id": medico["especialidad_id"]}).get("Item", {})
    turno = buscar_turno(medico["medico_id"], d["modalidad"], fecha, hora)

    for c in citas_del_paciente(uid):
        if c["estado"] in ACTIVAS and c["especialidad_id"] == medico["especialidad_id"] and c["fecha_hora_iso"] >= ahora_iso():
            raise ErrorApi(409, "CITA_DUPLICADA", f"Ya tienes una cita pendiente de {medico['especialidad_nombre']}. "
                           "Puedes reprogramarla.", {"cita_id": c["cita_id"]})

    numero = contadores.update_item(Key={"contador_id": f"CITA#{fecha[:4]}"}, UpdateExpression="ADD valor :uno",
                                    ExpressionAttributeValues={":uno": 1}, ReturnValues="UPDATED_NEW")["Attributes"]["valor"]
    cita_id = f"CS-{fecha[:4]}-{int(numero):04d}"
    ocupar_cupo(medico["medico_id"], fecha, hora, cita_id)

    nombre_paciente = f"{paciente['nombres']} {paciente['apellidos']}"
    cita = {"cita_id": cita_id, "paciente_id": uid, "paciente_nombre": nombre_paciente,
            "paciente_edad": calcular_edad(paciente["fecha_nacimiento"]), "medico_id": medico["medico_id"],
            "medico_nombre": medico["nombres_completos"], "especialidad_id": medico["especialidad_id"],
            "especialidad_nombre": medico["especialidad_nombre"], "fecha": fecha, "hora": hora,
            "fecha_hora_iso": f"{fecha}T{hora}:00-05:00", "modalidad": d["modalidad"],
            "duracion_minutos": turno["duracion_minutos"], "precio_referencial": esp.get("precio_referencial"),
            "motivo_consulta": d.get("motivo_consulta") or f"Consulta de {medico['especialidad_nombre']}",
            "estado": "CONFIRMADA", "fecha_creacion": ahora_iso(), "reprogramaciones": 0}
    if d["modalidad"] == "PRESENCIAL":
        cita["consultorio"] = turno.get("consultorio") or esp.get("consultorio_default")
    else:
        cita["enlace_teleconsulta"] = f"https://meet.jit.si/CitaSmart-{cita_id}-{secrets.token_hex(3)}"
    citas.put_item(Item=cita)

    notificar(uid, "CITA_CONFIRMADA", "Cita confirmada", f"{cita_id} · {medico['nombres_completos']} · {fecha} {hora}", cita_id)
    notificar(medico["medico_id"], "CAMBIO_AGENDA", "Agenda actualizada", f"{nombre_paciente} reservó una cita el {fecha} {hora}", cita_id)
    return {**con_estado(cita), "indicaciones_previas": esp.get("indicaciones_previas")}


def listar(usuario, params):
    uid = usuario["usuario_id"]
    todas = [con_estado(c) for c in citas_del_paciente(uid)]
    pendientes = sorted([c for c in todas if c["estado"] in ACTIVAS and not c["terminada"]], key=lambda c: c["fecha_hora_iso"])
    if params.get("tipo") == "historial":
        items = [c for c in todas if c not in pendientes
                 and params.get("especialidadId", c["especialidad_id"]) == c["especialidad_id"]
                 and params.get("desde", "") <= c["fecha"] <= params.get("hasta", "9999")]
        items.sort(key=lambda c: c["fecha_hora_iso"], reverse=True)
        for c in items:
            if c["estado"] == "ATENDIDA":
                atencion = atenciones.get_item(Key={"cita_id": c["cita_id"]}).get("Item", {})
                c["indicaciones"] = atencion.get("indicaciones_receta")
                c["diagnosticos_cie10"] = atencion.get("diagnosticos_cie10", [])
    else:
        items = pendientes
    paciente = pacientes.get_item(Key={"paciente_id": uid}).get("Item", {})
    return {"paciente_id": uid, "paciente_nombre": f"{paciente.get('nombres', '')} {paciente.get('apellidos', '')}".strip(),
            "hoy": ahora().strftime("%Y-%m-%d"), "telefono_policlinico": TELEFONO_POLICLINICO,
            "proxima": next((c for c in pendientes if c["estado"] == "CONFIRMADA"), None), "items": items}


def modificar(usuario, cita_id, d):
    cita = citas.get_item(Key={"cita_id": cita_id}).get("Item")
    if not cita:
        raise ErrorApi(404, "NO_ENCONTRADO", "Cita no encontrada")
    if cita["paciente_id"] != usuario["usuario_id"]:
        raise ErrorApi(403, "SIN_PERMISO", "Esta cita no es tuya")
    if cita["estado"] not in ACTIVAS:
        raise ErrorApi(409, "ESTADO_INVALIDO", "Esta cita ya no se puede modificar")
    if not con_estado(cita)["puede_modificar"]:
        raise ErrorApi(409, "FUERA_DE_PLAZO", "Faltan menos de 12 horas para tu cita. Comunícate con el policlínico.",
                       {"telefono_policlinico": TELEFONO_POLICLINICO})

    if d.get("accion") == "cancelar":
        citas.update_item(Key={"cita_id": cita_id}, UpdateExpression="SET estado = :e, cancelado_por = :p",
                          ExpressionAttributeValues={":e": "CANCELADA", ":p": "PACIENTE"})
        liberar_cupo(cita)
        notificar(cita["medico_id"], "CAMBIO_AGENDA", "Agenda actualizada",
                  f"{cita['paciente_nombre']} canceló su cita del {cita['fecha']} {cita['hora']}", cita_id)

    elif d.get("accion") == "reprogramar":
        fecha, hora = d.get("fecha"), d.get("hora")
        if not fecha or not hora:
            raise ErrorApi(400, "VALIDACION", "Faltan campos: fecha, hora")
        if (fecha, hora) == (cita["fecha"], cita["hora"]):
            raise ErrorApi(400, "MISMO_HORARIO", "Elige un horario distinto al actual")
        turno = buscar_turno(cita["medico_id"], cita["modalidad"], fecha, hora)
        ocupar_cupo(cita["medico_id"], fecha, hora, cita_id)
        liberar_cupo(cita)
        citas.update_item(Key={"cita_id": cita_id},
                          UpdateExpression="SET fecha = :f, hora = :h, fecha_hora_iso = :iso, estado = :e, "
                                           "duracion_minutos = :d, consultorio = :c ADD reprogramaciones :uno",
                          ExpressionAttributeValues={":f": fecha, ":h": hora, ":iso": f"{fecha}T{hora}:00-05:00",
                                                     ":e": "CONFIRMADA", ":d": turno["duracion_minutos"],
                                                     ":c": turno.get("consultorio") or cita.get("consultorio"), ":uno": 1})
        notificar(usuario["usuario_id"], "CITA_CONFIRMADA", "Cita reprogramada",
                  f"{cita_id} · {cita['medico_nombre']} · {fecha} {hora}", cita_id)
        notificar(cita["medico_id"], "CAMBIO_AGENDA", "Agenda actualizada",
                  f"{cita['paciente_nombre']} reprogramó su cita al {fecha} {hora}", cita_id)
    else:
        raise ErrorApi(400, "VALIDACION", "La acción debe ser 'reprogramar' o 'cancelar'")
    return con_estado(citas.get_item(Key={"cita_id": cita_id})["Item"])


def lambda_handler(event, context):
    usuario = event["requestContext"]["authorizer"]["lambda"]
    ruta = event["routeKey"]
    body = json.loads(event.get("body") or "{}")
    try:
        if usuario["rol"] != "PACIENTE":
            raise ErrorApi(403, "SIN_PERMISO", "Esta opción es solo para pacientes")
        if ruta == "POST /citas":
            return respuesta(201, {"success": True, "data": reservar(usuario, body)})
        if ruta == "GET /citas":
            return respuesta(200, {"success": True, "data": listar(usuario, event.get("queryStringParameters") or {})})
        return respuesta(200, {"success": True, "data": modificar(usuario, event["pathParameters"]["id"], body)})
    except ErrorApi as e:
        status, code, message, *data = e.args
        return respuesta(status, {"success": False, "code": code, "message": message, "data": data[0] if data else None})
