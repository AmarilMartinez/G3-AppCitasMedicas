import base64
import hashlib
import hmac
import json
import os
import secrets
import time
from datetime import datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Attr

db = boto3.resource("dynamodb")
usuarios = db.Table("cs_usuarios")
pacientes = db.Table("cs_pacientes")
LIMA = timezone(timedelta(hours=-5))


class ErrorApi(Exception):
    pass


def respuesta(status, cuerpo):
    return {"statusCode": status, "headers": {"Content-Type": "application/json"},
            "body": json.dumps(cuerpo, ensure_ascii=False, default=lambda n: int(n) if n % 1 == 0 else float(n))}


def ahora():
    return datetime.now(LIMA)


def encriptar(password, sal=None):
    sal = sal or secrets.token_hex(8)
    return sal + "$" + hashlib.sha256((sal + password).encode()).hexdigest()


def password_correcto(password, guardado):
    return guardado and encriptar(password, guardado.split("$")[0]) == guardado


def crear_token(usuario_id, rol):
    b64 = lambda texto: base64.urlsafe_b64encode(texto).decode().rstrip("=")
    expira = int(time.time()) + 12 * 3600
    cabecera = b64(json.dumps({"alg": "HS256", "typ": "JWT"}).encode())
    carga = b64(json.dumps({"sub": usuario_id, "rol": rol, "exp": expira}).encode())
    firma = b64(hmac.new(os.environ["JWT_SECRET"].encode(), f"{cabecera}.{carga}".encode(), hashlib.sha256).digest())
    return f"{cabecera}.{carga}.{firma}", datetime.fromtimestamp(expira, LIMA).isoformat()


def sesion(u):
    token, expira = crear_token(u["usuario_id"], u["rol"])
    return {"token": token, "expira_en": expira,
            "usuario": {"usuario_id": u["usuario_id"], "rol": u["rol"], "nombre_mostrar": u.get("nombre_mostrar", "")}}


def buscar_usuario(dato):
    dato = dato.strip().lower()
    if len(dato) == 8 and dato.isdigit():
        return usuarios.get_item(Key={"usuario_id": dato}).get("Item")
    campo = "correo" if "@" in dato else "celular"
    encontrados = usuarios.scan(FilterExpression=Attr(campo).eq(dato))["Items"]
    return encontrados[0] if encontrados else None


def registro(d):
    faltan = [c for c in ("dni", "nombres", "apellidos", "fecha_nacimiento", "celular", "correo", "password") if not d.get(c)]
    if faltan:
        raise ErrorApi(400, "VALIDACION", "Faltan campos: " + ", ".join(faltan))
    if len(d["dni"]) != 8 or len(d["celular"]) != 9 or len(d["password"]) < 8:
        raise ErrorApi(400, "VALIDACION", "DNI de 8 dígitos, celular de 9 y contraseña de 8 caracteres como mínimo")
    if d.get("consentimiento_datos") is not True:
        raise ErrorApi(400, "VALIDACION", "Debes aceptar el tratamiento de datos personales")
    d["correo"] = d["correo"].strip().lower()

    if usuarios.get_item(Key={"usuario_id": d["dni"]}).get("Item"):
        raise ErrorApi(409, "DNI_REGISTRADO", "Este DNI ya tiene una cuenta")
    if usuarios.scan(FilterExpression=Attr("correo").eq(d["correo"]))["Items"]:
        raise ErrorApi(409, "CORREO_REGISTRADO", "Este correo ya está registrado")
    if usuarios.scan(FilterExpression=Attr("celular").eq(d["celular"]))["Items"]:
        raise ErrorApi(409, "CELULAR_REGISTRADO", "Este celular ya está registrado")

    usuario = {"usuario_id": d["dni"], "rol": "PACIENTE", "correo": d["correo"], "celular": d["celular"],
               "password_hash": encriptar(d["password"]), "nombre_mostrar": d["nombres"],
               "fecha_registro": ahora().isoformat(timespec="seconds")}
    usuarios.put_item(Item=usuario)
    pacientes.put_item(Item={"paciente_id": d["dni"], "nombres": d["nombres"], "apellidos": d["apellidos"],
                             "fecha_nacimiento": d["fecha_nacimiento"], "celular": d["celular"], "correo": d["correo"],
                             "consentimiento_datos": True, "historia_clinica_nro": d["dni"][-5:]})
    return sesion(usuario)


def login(d):
    u = buscar_usuario(d.get("usuario", ""))
    if not u or not password_correcto(d.get("password", ""), u.get("password_hash")):
        raise ErrorApi(401, "CREDENCIALES_INVALIDAS", "Usuario o contraseña incorrectos")
    return sesion(u)


def recuperar(d):
    u = buscar_usuario(d.get("usuario", ""))
    if not d.get("codigo"):
        if not u:
            return {"mensaje": "Si el usuario existe, te enviamos un código de 6 dígitos"}
        codigo = f"{secrets.randbelow(1000000):06d}"
        vence = (ahora() + timedelta(minutes=10)).isoformat(timespec="seconds")
        usuarios.update_item(Key={"usuario_id": u["usuario_id"]},
                             UpdateExpression="SET codigo_recuperacion = :c, expiracion_codigo = :e",
                             ExpressionAttributeValues={":c": codigo, ":e": vence})
        return {"mensaje": "Si el usuario existe, te enviamos un código de 6 dígitos", "codigo_demo": codigo}

    if not u or u.get("codigo_recuperacion") != str(d["codigo"]) or u["expiracion_codigo"] < ahora().isoformat(timespec="seconds"):
        raise ErrorApi(400, "OTP_INVALIDO", "El código es incorrecto o ya venció")
    if len(d.get("nueva_password", "")) < 8:
        raise ErrorApi(400, "VALIDACION", "La contraseña debe tener al menos 8 caracteres")
    usuarios.update_item(Key={"usuario_id": u["usuario_id"]},
                         UpdateExpression="SET password_hash = :p REMOVE codigo_recuperacion, expiracion_codigo",
                         ExpressionAttributeValues={":p": encriptar(d["nueva_password"])})
    return {"mensaje": "Tu contraseña se actualizó. Ya puedes iniciar sesión"}


def lambda_handler(event, context):
    ruta = event["routeKey"]
    body = json.loads(event.get("body") or "{}")
    try:
        if ruta == "POST /auth/registro":
            return respuesta(201, {"success": True, "data": registro(body)})
        if ruta == "POST /auth/login":
            return respuesta(200, {"success": True, "data": login(body)})
        return respuesta(200, {"success": True, "data": recuperar(body)})
    except ErrorApi as e:
        status, code, message = e.args
        return respuesta(status, {"success": False, "code": code, "message": message})
