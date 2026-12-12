package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class FichaPaciente(
    val paciente: Paciente,
    val cita: Cita,
    val atencion: Atencion?,
    val historial: List<AtencionPrevia>
)

data class Paciente(
    val id: String,
    val nombres: String,
    val apellidos: String,
    val edad: Int,
    val fechaNacimiento: String,
    val historiaClinicaNro: String,
    val celular: String
)

data class AtencionPrevia(
    val citaId: String,
    val fecha: String,
    val medicoNombre: String,
    val especialidadNombre: String,
    val diagnosticos: List<Diagnostico>,
    val indicacionesReceta: String
)
