package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Horarios(
    val turnos: List<Turno>,
    val bloqueos: List<Bloqueo>
)

data class Turno(
    val id: String,
    val diaSemana: Int,
    val diaNombre: String,
    val horaInicio: String,
    val horaFin: String,
    val modalidad: String,
    val duracionMinutos: Int,
    val consultorio: String?
)

data class Bloqueo(
    val id: String,
    val fecha: String,
    val motivo: String,
    val citasAfectadas: Int,
    val pacientes: List<PacienteAfectado>
)

data class PacienteAfectado(
    val citaId: String,
    val hora: String,
    val pacienteNombre: String
)
