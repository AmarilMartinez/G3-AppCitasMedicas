package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Agenda(
    val medicoId: String,
    val medicoNombre: String,
    val especialidadNombre: String,
    val fotoUrl: String,
    val enTurno: Boolean,
    val avisosNoLeidos: Int,
    val vista: String,
    val fecha: String,
    val desde: String,
    val hasta: String,
    val total: Int,
    val pendientes: Int,
    val atendidas: Int,
    val teleconsultas: Int,
    val citas: List<Cita>
)
