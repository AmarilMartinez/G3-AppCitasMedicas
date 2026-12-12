package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Disponibilidad(
    val medico: Medico,
    val precioReferencial: Double,
    val indicacionesPrevias: String,
    val modalidad: String,
    val hoy: String,
    val proximaFechaDisponible: String?,
    val dias: List<DiaDisponible>
)

data class DiaDisponible(
    val fecha: String,
    val estado: String,
    val cuposLibres: Int,
    val horarios: List<HorarioLibre>
)

data class HorarioLibre(
    val hora: String,
    val modalidad: String,
    val consultorio: String?,
    val duracionMinutos: Int
)
