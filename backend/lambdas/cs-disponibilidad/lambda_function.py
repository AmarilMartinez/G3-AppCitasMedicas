import json
from datetime import datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Key

db = boto3.resource("dynamodb")
medicos = db.Table("cs_medicos")
especialidades = db.Table("cs_especialidades")
horarios = db.Table("cs_horarios_medico")
LIMA = timezone(timedelta(hours=-5))


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def horas_del_turno(turno):
    paso = timedelta(minutes=int(turno["duracion_minutos"]))
    hora = datetime.strptime(turno["hora_inicio"], "%H:%M")
    fin = datetime.strptime(turno["hora_fin"], "%H:%M")
    horas = []
    while hora + paso <= fin:
        horas.append(hora.strftime("%H:%M"))
        hora += paso
    return horas


def dias_disponibles(medico_id, modalidad, desde, hasta):
    items = horarios.query(KeyConditionExpression=Key("medico_id").eq(medico_id))["Items"]
    turnos = [i for i in items if i["horario_id"].startswith("TURNO#") and modalidad in (None, i["modalidad"])]
    bloqueos = [i["fecha_bloqueada"] for i in items if i["horario_id"].startswith("BLOQUEO#")]
    ocupados = [i["horario_id"][5:] for i in items if i["horario_id"].startswith("CUPO#")]
    ahora = datetime.now(LIMA)
    dias = []
    for n in range(31):
        dia = ahora + timedelta(days=n)
        fecha = dia.strftime("%Y-%m-%d")
        del_dia = [t for t in turnos if int(t["dia_semana"]) == dia.isoweekday()]
        if not del_dia or fecha in bloqueos or fecha < (desde or "") or fecha > (hasta or "9999"):
            continue
        libres = [{"hora": h, "modalidad": t["modalidad"], "consultorio": t.get("consultorio"),
                   "duracion_minutos": int(t["duracion_minutos"])}
                  for t in del_dia for h in horas_del_turno(t)
                  if f"{fecha}T{h}" not in ocupados and (n > 0 or h > ahora.strftime("%H:%M"))]
        libres.sort(key=lambda x: x["hora"])
        dias.append({"fecha": fecha, "estado": "LIBRE" if libres else "SIN_CUPO", "cupos_libres": len(libres), "horarios": libres})
    return dias


def lambda_handler(event, context):
    medico_id = event["pathParameters"]["id"]
    params = event.get("queryStringParameters") or {}
    m = medicos.get_item(Key={"medico_id": medico_id}).get("Item")
    if not m:
        return respuesta(404, {"success": False, "code": "NO_ENCONTRADO", "message": "Médico no encontrado"})
    esp = especialidades.get_item(Key={"especialidad_id": m["especialidad_id"]}).get("Item", {})
    dias = dias_disponibles(medico_id, params.get("modalidad"), params.get("desde"), params.get("hasta"))
    return respuesta(200, {"success": True, "data": {
        "medico": {"medico_id": medico_id, "nombres_completos": m["nombres_completos"], "foto_url": m.get("foto_url"),
                   "especialidad_id": m["especialidad_id"], "especialidad_nombre": m["especialidad_nombre"]},
        "especialidad": {"precio_referencial": esp.get("precio_referencial"), "indicaciones_previas": esp.get("indicaciones_previas")},
        "modalidad": params.get("modalidad"), "hoy": datetime.now(LIMA).strftime("%Y-%m-%d"),
        "dias": dias, "proxima_fecha_disponible": next((d["fecha"] for d in dias if d["estado"] == "LIBRE"), None)}})
