package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class CrearBloqueoRequestDto(
    val fecha: String,
    val motivo: String,
    val tipo: String = "BLOQUEO"
)
