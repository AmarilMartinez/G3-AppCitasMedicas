import json
from datetime import datetime, timedelta, timezone
from decimal import Decimal

import boto3

db = boto3.resource("dynamodb")
citas = db.Table("cs_citas")
atenciones = db.Table("cs_atenciones")
LIMA = timezone(timedelta(hours=-5))


class ErrorApi(Exception):
    pass


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def registrar(medico_id, cita_id, d):
    cita = citas.get_item(Key={"cita_id": cita_id}).get("Item")
    if not cita:
        raise ErrorApi(404, "NO_ENCONTRADO", "Cita no encontrada")
    if cita["medico_id"] != medico_id:
        raise ErrorApi(403, "SIN_PERMISO", "Esta cita no es de tu agenda")
    if cita["estado"] != "CONFIRMADA":
        raise ErrorApi(409, "ESTADO_INVALIDO", "Esta cita ya fue registrada o no está vigente")

    ahora = datetime.now(LIMA)
    inicio = datetime.fromisoformat(cita["fecha_hora_iso"])
    atencion = None
    if d.get("resultado") == "NO_ASISTIO":
        if ahora < inicio + timedelta(minutes=15):
            raise ErrorApi(409, "ESTADO_INVALIDO", "Podrás marcar 'No asistió' 15 minutos después de la hora de la cita")
    elif d.get("resultado") == "ATENDIDA":
        if ahora < inicio - timedelta(minutes=10):
            raise ErrorApi(409, "ESTADO_INVALIDO", "Aún no es la hora de esta cita")
        diagnosticos = d.get("diagnosticos_cie10") or []
        if not diagnosticos or not all(x.get("codigo") for x in diagnosticos):
            raise ErrorApi(400, "VALIDACION", "Registra al menos un diagnóstico CIE-10 con su código")
        atencion = {"cita_id": cita_id, "paciente_id": cita["paciente_id"], "medico_id": medico_id,
                    "medico_nombre": cita["medico_nombre"], "especialidad_nombre": cita["especialidad_nombre"],
                    "fecha_atencion_iso": ahora.isoformat(timespec="seconds"), "triaje": d.get("triaje", {}),
                    "diagnosticos_cie10": [{"codigo": x["codigo"].upper(), "descripcion": x.get("descripcion", "")} for x in diagnosticos],
                    "observaciones_consulta": d.get("observaciones_consulta", ""),
                    "indicaciones_receta": d.get("indicaciones_receta", "")}
        atenciones.put_item(Item=atencion)
    else:
        raise ErrorApi(400, "VALIDACION", "El resultado debe ser 'ATENDIDA' o 'NO_ASISTIO'")

    citas.update_item(Key={"cita_id": cita_id}, UpdateExpression="SET estado = :e",
                      ExpressionAttributeValues={":e": d["resultado"]})
    return {"cita": {**cita, "estado": d["resultado"]}, "atencion": atencion}


def lambda_handler(event, context):
    usuario = event["requestContext"]["authorizer"]["lambda"]
    try:
        if usuario["rol"] != "MEDICO":
            raise ErrorApi(403, "SIN_PERMISO", "Esta opción es solo para médicos")
        body = json.loads(event.get("body") or "{}", parse_float=Decimal)
        data = registrar(usuario["usuario_id"], event["pathParameters"]["id"], body)
        return respuesta(201, {"success": True, "data": data})
    except ErrorApi as e:
        status, code, message = e.args
        return respuesta(status, {"success": False, "code": code, "message": message})
