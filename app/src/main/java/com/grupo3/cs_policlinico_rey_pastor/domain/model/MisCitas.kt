package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class MisCitas(
    val pacienteId: String,
    val pacienteNombre: String,
    val hoy: String,
    val telefonoPoliclinico: String,
    val proxima: Cita?,
    val citas: List<Cita>
)
