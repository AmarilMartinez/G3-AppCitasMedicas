package com.grupo3.cs_policlinico_rey_pastor.domain.model

class ErrorApi(
    val codigo: String?,
    mensaje: String,
    val datos: Map<String, String> = emptyMap()
) : Exception(mensaje)
