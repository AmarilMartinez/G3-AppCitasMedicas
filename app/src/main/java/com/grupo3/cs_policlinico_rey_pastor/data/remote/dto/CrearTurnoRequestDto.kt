package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class CrearTurnoRequestDto(
    val diaSemana: Int,
    val horaInicio: String,
    val horaFin: String,
    val modalidad: String,
    val duracionMinutos: Int,
    val tipo: String = "TURNO"
)
