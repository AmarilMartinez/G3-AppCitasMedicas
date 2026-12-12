package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class RegistrarAtencionRequestDto(
    val resultado: String,
    val triaje: TriajeDto? = null,
    val diagnosticosCie10: List<DiagnosticoDto>? = null,
    val observacionesConsulta: String? = null,
    val indicacionesReceta: String? = null
)
