import json

import boto3
from boto3.dynamodb.conditions import Key

db = boto3.resource("dynamodb")
notificaciones = db.Table("cs_notificaciones")


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def de_usuario(usuario_id):
    return notificaciones.query(KeyConditionExpression=Key("usuario_id").eq(usuario_id), ScanIndexForward=False)["Items"]


def listar(usuario_id):
    todas = de_usuario(usuario_id)
    items = [{"id": n["notificacion_id"], "tipo": n["tipo"], "titulo": n["titulo"], "mensaje": n["mensaje"],
              "cita_id": n.get("cita_id"), "enlace_accion": n.get("enlace_accion"), "leido": n["leido"],
              "fecha": n["fecha_creacion_iso"]} for n in todas[:30]]
    return {"items": items, "no_leidas": sum(1 for n in todas if not n["leido"])}


def marcar_leidas(usuario_id, d):
    if d.get("todas"):
        ids = [n["notificacion_id"] for n in de_usuario(usuario_id) if not n["leido"]]
    else:
        ids = [d["id"]]
    for notificacion_id in ids:
        notificaciones.update_item(Key={"usuario_id": usuario_id, "notificacion_id": notificacion_id},
                                   UpdateExpression="SET leido = :t", ExpressionAttributeValues={":t": True})
    return {"marcadas": len(ids), "no_leidas": listar(usuario_id)["no_leidas"]}


def lambda_handler(event, context):
    usuario_id = event["requestContext"]["authorizer"]["lambda"]["usuario_id"]
    if event["routeKey"] == "GET /notificaciones":
        return respuesta(200, {"success": True, "data": listar(usuario_id)})
    body = json.loads(event.get("body") or "{}")
    if not body.get("id") and not body.get("todas"):
        return respuesta(400, {"success": False, "code": "VALIDACION", "message": "Envía 'id' o 'todas': true"})
    return respuesta(200, {"success": True, "data": marcar_leidas(usuario_id, body)})
