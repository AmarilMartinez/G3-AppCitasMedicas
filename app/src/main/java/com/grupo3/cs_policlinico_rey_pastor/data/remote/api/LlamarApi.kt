package com.grupo3.cs_policlinico_rey_pastor.data.remote.api

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.ApiResponseDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import retrofit2.HttpException
import java.io.IOException

const val MENSAJE_GENERICO = "Ocurrió un problema, intenta de nuevo"
const val CODIGO_SESION_VENCIDA = "SESION_VENCIDA"

suspend fun <T> llamarApi(peticion: suspend () -> ApiResponseDto<T>): T {
    val respuesta = try {
        peticion()
    } catch (e: HttpException) {
        throw leerError(e)
    } catch (e: IOException) {
        throw ErrorApi(null, MENSAJE_GENERICO)
    }
    return respuesta.data ?: throw ErrorApi(respuesta.code, respuesta.message ?: MENSAJE_GENERICO)
}

private fun leerError(e: HttpException): ErrorApi {
    val cuerpo = runCatching {
        JsonParser.parseString(e.response()?.errorBody()?.string()).asJsonObject
    }.getOrNull()

    if (cuerpo == null || !cuerpo.has("success")) {
        return if (e.code() == 401 || e.code() == 403) {
            ErrorApi(CODIGO_SESION_VENCIDA, "Tu sesión venció, vuelve a iniciar sesión")
        } else {
            ErrorApi(null, MENSAJE_GENERICO)
        }
    }

    val datos = cuerpo.get("data")
        ?.takeIf { it.isJsonObject }
        ?.asJsonObject
        ?.entrySet()
        ?.filter { it.value.isJsonPrimitive }
        ?.associate { it.key to it.value.asString }
        .orEmpty()

    return ErrorApi(
        codigo = cuerpo.texto("code"),
        mensaje = cuerpo.texto("message") ?: MENSAJE_GENERICO,
        datos = datos
    )
}

private fun JsonObject.texto(campo: String): String? {
    return get(campo)?.takeIf { it.isJsonPrimitive }?.asString
}
