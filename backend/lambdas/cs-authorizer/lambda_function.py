import base64
import hashlib
import hmac
import json
import os
import time


def lambda_handler(event, context):
    try:
        token = event["headers"]["authorization"].replace("Bearer ", "")
        cabecera, carga, firma = token.split(".")
        clave = os.environ["JWT_SECRET"].encode()
        esperada = base64.urlsafe_b64encode(hmac.new(clave, f"{cabecera}.{carga}".encode(), hashlib.sha256).digest())
        datos = json.loads(base64.urlsafe_b64decode(carga + "=="))
        if hmac.compare_digest(firma, esperada.decode().rstrip("=")) and datos["exp"] > time.time():
            return {"isAuthorized": True, "context": {"usuario_id": datos["sub"], "rol": datos["rol"]}}
    except Exception:
        pass
    return {"isAuthorized": False}
