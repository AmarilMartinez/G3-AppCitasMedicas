import json
from datetime import date, datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Attr, Key

db = boto3.resource("dynamodb")
pacientes = db.Table("cs_pacientes")
medicos = db.Table("cs_medicos")
horarios = db.Table("cs_horarios_medico")
citas = db.Table("cs_citas")
atenciones = db.Table("cs_atenciones")
notificaciones = db.Table("cs_notificaciones")
LIMA = timezone(timedelta(hours=-5))


class ErrorApi(Exception):
    pass


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def ahora():
    return datetime.now(LIMA)


def calcular_edad(fecha_nacimiento):
    n = date.fromisoformat(fecha_nacimiento)
    hoy = ahora().date()
    return hoy.year - n.year - ((hoy.month, hoy.day) < (n.month, n.day))


def con_estado(cita):
    inicio = datetime.fromisoformat(cita["fecha_hora_iso"])
    fin = inicio + timedelta(minutes=int(cita["duracion_minutos"]))
    pendiente = cita["estado"] == "CONFIRMADA"
    puede_unirse = cita["modalidad"] == "TELECONSULTA" and pendiente and inicio - timedelta(minutes=10) <= ahora() <= fin
    return {**cita, "minutos_para_inicio": int((inicio - ahora()).total_seconds() // 60),
            "puede_unirse": puede_unirse, "enlace_teleconsulta": cita.get("enlace_teleconsulta") if puede_unirse else None,
            "terminada": ahora() > fin,
            "puede_atender": pendiente and ahora() >= inicio - timedelta(minutes=10),
            "puede_marcar_no_asistio": pendiente and ahora() >= inicio + timedelta(minutes=15)}


def en_turno(medico_id):
    hoy, hora = ahora().strftime("%Y-%m-%d"), ahora().strftime("%H:%M")
    if horarios.get_item(Key={"medico_id": medico_id, "horario_id": f"BLOQUEO#{hoy}"}).get("Item"):
        return False
    turnos = horarios.query(KeyConditionExpression=Key("medico_id").eq(medico_id)
                            & Key("horario_id").begins_with(f"TURNO#{ahora().isoweekday()}#"))["Items"]
    return any(t["hora_inicio"] <= hora < t["hora_fin"] for t in turnos)


def ver_agenda(medico_id, params):
    fecha = params.get("fecha") or ahora().strftime("%Y-%m-%d")
    vista = params.get("vista", "dia")
    inicio = fin = date.fromisoformat(fecha)
    if vista == "semana":
        inicio = inicio - timedelta(days=inicio.weekday())
        fin = inicio + timedelta(days=6)
    lista = citas.query(IndexName="GSI_MedicoAgenda", KeyConditionExpression=Key("medico_id").eq(medico_id)
                        & Key("fecha_hora_iso").between(f"{inicio}T00:00:00-05:00", f"{fin}T23:59:59-05:00"))["Items"]
    items = [con_estado(c) for c in sorted(lista, key=lambda c: c["fecha_hora_iso"])
             if c["estado"] in ("CONFIRMADA", "ATENDIDA", "NO_ASISTIO")]
    m = medicos.get_item(Key={"medico_id": medico_id}).get("Item")
    if not m:
        raise ErrorApi(404, "NO_ENCONTRADO", "Médico no encontrado")
    avisos = notificaciones.query(KeyConditionExpression=Key("usuario_id").eq(medico_id), FilterExpression=Attr("leido").eq(False))["Items"]
    return {"medico": {"medico_id": medico_id, "nombres_completos": m["nombres_completos"], "foto_url": m.get("foto_url"),
                       "especialidad_nombre": m["especialidad_nombre"], "en_turno": en_turno(medico_id)},
            "avisos_no_leidos": len(avisos), "vista": vista, "fecha": fecha, "desde": str(inicio), "hasta": str(fin),
            "resumen": {"total": len(items),
                        "pendientes": sum(1 for c in items if c["estado"] == "CONFIRMADA"),
                        "atendidas": sum(1 for c in items if c["estado"] == "ATENDIDA"),
                        "teleconsultas": sum(1 for c in items if c["modalidad"] == "TELECONSULTA")},
            "items": items}


def ver_ficha(medico_id, paciente_id, cita_id):
    if not cita_id:
        raise ErrorApi(400, "VALIDACION", "Falta citaId")
    cita = citas.get_item(Key={"cita_id": cita_id}).get("Item")
    if not cita:
        raise ErrorApi(404, "NO_ENCONTRADO", "Cita no encontrada")
    if cita["medico_id"] != medico_id or cita["paciente_id"] != paciente_id:
        raise ErrorApi(403, "SIN_PERMISO", "Esta cita no es de tu agenda")
    p = pacientes.get_item(Key={"paciente_id": paciente_id})["Item"]
    anteriores = atenciones.query(IndexName="GSI_HistorialPaciente", KeyConditionExpression=Key("paciente_id").eq(paciente_id),
                                  ScanIndexForward=False, Limit=10)["Items"]
    return {"paciente": {"paciente_id": paciente_id, "nombres": p["nombres"], "apellidos": p["apellidos"],
                         "edad": calcular_edad(p["fecha_nacimiento"]), "fecha_nacimiento": p["fecha_nacimiento"],
                         "historia_clinica_nro": p.get("historia_clinica_nro"), "celular": p["celular"]},
            "cita": con_estado(cita),
            "atencion": atenciones.get_item(Key={"cita_id": cita_id}).get("Item"),
            "historial": [{"cita_id": a["cita_id"], "fecha": a["fecha_atencion_iso"][:10], "medico_nombre": a["medico_nombre"],
                           "especialidad_nombre": a.get("especialidad_nombre"), "diagnosticos_cie10": a["diagnosticos_cie10"],
                           "indicaciones_receta": a.get("indicaciones_receta")} for a in anteriores if a["cita_id"] != cita_id]}


def lambda_handler(event, context):
    usuario = event["requestContext"]["authorizer"]["lambda"]
    params = event.get("queryStringParameters") or {}
    try:
        if usuario["rol"] != "MEDICO":
            raise ErrorApi(403, "SIN_PERMISO", "Esta opción es solo para médicos")
        if event["routeKey"] == "GET /agenda":
            return respuesta(200, {"success": True, "data": ver_agenda(usuario["usuario_id"], params)})
        data = ver_ficha(usuario["usuario_id"], event["pathParameters"]["id"], params.get("citaId"))
        return respuesta(200, {"success": True, "data": data})
    except ErrorApi as e:
        status, code, message = e.args
        return respuesta(status, {"success": False, "code": code, "message": message})
