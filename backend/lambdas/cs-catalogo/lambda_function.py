import json
import unicodedata
from datetime import datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Key

db = boto3.resource("dynamodb")
especialidades = db.Table("cs_especialidades")
medicos = db.Table("cs_medicos")
horarios = db.Table("cs_horarios_medico")
LIMA = timezone(timedelta(hours=-5))


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def sin_tildes(texto):
    return unicodedata.normalize("NFD", (texto or "").lower()).encode("ascii", "ignore").decode()


def horas_del_turno(turno):
    paso = timedelta(minutes=int(turno["duracion_minutos"]))
    hora = datetime.strptime(turno["hora_inicio"], "%H:%M")
    fin = datetime.strptime(turno["hora_fin"], "%H:%M")
    horas = []
    while hora + paso <= fin:
        horas.append(hora.strftime("%H:%M"))
        hora += paso
    return horas


def proxima_fecha_libre(medico_id, modalidad):
    items = horarios.query(KeyConditionExpression=Key("medico_id").eq(medico_id))["Items"]
    turnos = [i for i in items if i["horario_id"].startswith("TURNO#") and modalidad in (None, i["modalidad"])]
    bloqueos = [i["fecha_bloqueada"] for i in items if i["horario_id"].startswith("BLOQUEO#")]
    ocupados = [i["horario_id"][5:] for i in items if i["horario_id"].startswith("CUPO#")]
    ahora = datetime.now(LIMA)
    for n in range(31):
        dia = ahora + timedelta(days=n)
        fecha = dia.strftime("%Y-%m-%d")
        if fecha in bloqueos:
            continue
        for t in turnos:
            if int(t["dia_semana"]) == dia.isoweekday():
                if any(f"{fecha}T{h}" not in ocupados and (n > 0 or h > ahora.strftime("%H:%M")) for h in horas_del_turno(t)):
                    return fecha
    return None


def listar_especialidades(params):
    modalidad = params.get("modalidad")
    lista = [e for e in especialidades.scan()["Items"] if not modalidad or modalidad in e["modalidades"]]
    lista.sort(key=lambda e: e["nombre"])
    return {"items": [{"especialidad_id": e["especialidad_id"], "nombre": e["nombre"], "modalidades": e["modalidades"],
                       "precio_referencial": e.get("precio_referencial"), "consultorio_default": e.get("consultorio_default"),
                       "indicaciones_previas": e.get("indicaciones_previas")} for e in lista]}


def listar_medicos(params):
    modalidad, texto = params.get("modalidad"), sin_tildes(params.get("q"))
    lista = medicos.scan()["Items"]
    if params.get("especialidadId"):
        lista = [m for m in lista if m["especialidad_id"] == params["especialidadId"]]
    if modalidad:
        lista = [m for m in lista if modalidad in m.get("modalidades", [])]
    if texto:
        lista = [m for m in lista if texto in sin_tildes(m["nombres_completos"]) or texto in sin_tildes(m["especialidad_nombre"])]
    items = []
    for m in sorted(lista, key=lambda x: x["nombres_completos"]):
        proxima = proxima_fecha_libre(m["medico_id"], modalidad)
        items.append({"medico_id": m["medico_id"], "nombres_completos": m["nombres_completos"],
                      "especialidad_id": m["especialidad_id"], "especialidad_nombre": m["especialidad_nombre"],
                      "foto_url": m.get("foto_url"), "modalidades": m.get("modalidades", []),
                      "dias_atencion_resumen": m.get("dias_atencion_resumen", ""),
                      "con_cupos": proxima is not None, "proxima_fecha_disponible": proxima})
    return {"total": len(items), "items": items}


def lambda_handler(event, context):
    params = event.get("queryStringParameters") or {}
    if event["routeKey"] == "GET /especialidades":
        return respuesta(200, {"success": True, "data": listar_especialidades(params)})
    return respuesta(200, {"success": True, "data": listar_medicos(params)})
