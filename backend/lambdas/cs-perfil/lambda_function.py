import json
from datetime import date

import boto3
from boto3.dynamodb.conditions import Attr

db = boto3.resource("dynamodb")
usuarios = db.Table("cs_usuarios")
pacientes = db.Table("cs_pacientes")
medicos = db.Table("cs_medicos")


class ErrorApi(Exception):
    pass


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def calcular_edad(fecha_nacimiento):
    n = date.fromisoformat(fecha_nacimiento)
    hoy = date.today()
    return hoy.year - n.year - ((hoy.month, hoy.day) < (n.month, n.day))


def ver(usuario):
    uid = usuario["usuario_id"]
    if usuario["rol"] == "PACIENTE":
        p = pacientes.get_item(Key={"paciente_id": uid}).get("Item")
        if not p:
            raise ErrorApi(404, "NO_ENCONTRADO", "Paciente no encontrado")
        return {"rol": "PACIENTE", "dni": uid, "nombres": p["nombres"], "apellidos": p["apellidos"],
                "fecha_nacimiento": p["fecha_nacimiento"], "edad": calcular_edad(p["fecha_nacimiento"]),
                "historia_clinica_nro": p.get("historia_clinica_nro"), "celular": p["celular"], "correo": p["correo"]}
    m = medicos.get_item(Key={"medico_id": uid}).get("Item")
    if not m:
        raise ErrorApi(404, "NO_ENCONTRADO", "Médico no encontrado")
    return {"rol": "MEDICO", "dni": uid, "nombres_completos": m["nombres_completos"], "cmp": m.get("cmp"),
            "especialidad_id": m.get("especialidad_id"), "especialidad_nombre": m.get("especialidad_nombre"),
            "foto_url": m.get("foto_url"), "celular": m.get("celular"), "correo": m.get("correo")}


def editar(usuario, d):
    uid = usuario["usuario_id"]
    actual = ver(usuario)
    celular = d.get("celular") or actual["celular"]
    correo = (d.get("correo") or actual["correo"]).strip().lower()
    if len(celular) != 9 or "@" not in correo:
        raise ErrorApi(400, "VALIDACION", "Celular de 9 dígitos y correo válido")

    otros = Attr("usuario_id").ne(uid)
    if usuarios.scan(FilterExpression=Attr("correo").eq(correo) & otros)["Items"]:
        raise ErrorApi(409, "CORREO_REGISTRADO", "Ese correo ya está registrado")
    if usuarios.scan(FilterExpression=Attr("celular").eq(celular) & otros)["Items"]:
        raise ErrorApi(409, "CELULAR_REGISTRADO", "Ese celular ya está registrado")

    cambios = {"UpdateExpression": "SET celular = :c, correo = :m", "ExpressionAttributeValues": {":c": celular, ":m": correo}}
    usuarios.update_item(Key={"usuario_id": uid}, **cambios)
    if usuario["rol"] == "PACIENTE":
        pacientes.update_item(Key={"paciente_id": uid}, **cambios)
    else:
        medicos.update_item(Key={"medico_id": uid}, **cambios)
    return ver(usuario)


def lambda_handler(event, context):
    usuario = event["requestContext"]["authorizer"]["lambda"]
    try:
        if event["routeKey"] == "GET /perfil":
            return respuesta(200, {"success": True, "data": ver(usuario)})
        return respuesta(200, {"success": True, "data": editar(usuario, json.loads(event.get("body") or "{}"))})
    except ErrorApi as e:
        status, code, message = e.args
        return respuesta(status, {"success": False, "code": code, "message": message})
