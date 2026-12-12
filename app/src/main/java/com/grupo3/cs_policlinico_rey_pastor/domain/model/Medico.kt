package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Medico(
    val id: String,
    val nombresCompletos: String,
    val especialidadId: String,
    val especialidadNombre: String,
    val fotoUrl: String,
    val modalidades: List<String>,
    val diasAtencionResumen: String,
    val conCupos: Boolean,
    val proximaFechaDisponible: String?
)
