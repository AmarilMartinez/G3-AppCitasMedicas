package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class CrearCitaRequestDto(
    val medicoId: String,
    val modalidad: String,
    val fecha: String,
    val hora: String,
    val motivoConsulta: String? = null
)
