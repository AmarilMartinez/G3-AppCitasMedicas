package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class ActualizarCitaRequestDto(
    val accion: String,
    val fecha: String? = null,
    val hora: String? = null
)
