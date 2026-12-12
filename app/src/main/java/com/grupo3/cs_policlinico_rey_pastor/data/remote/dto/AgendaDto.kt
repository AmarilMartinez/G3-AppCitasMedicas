package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Agenda

data class AgendaDto(
    val medico: MedicoAgendaDto?,
    val avisosNoLeidos: Int?,
    val vista: String?,
    val fecha: String?,
    val desde: String?,
    val hasta: String?,
    val resumen: ResumenAgendaDto?,
    val items: List<CitaDto>?
) {
    fun toDomain(): Agenda {
        return Agenda(
            medicoId = medico?.medicoId.orEmpty(),
            medicoNombre = medico?.nombresCompletos.orEmpty(),
            especialidadNombre = medico?.especialidadNombre.orEmpty(),
            fotoUrl = medico?.fotoUrl.orEmpty(),
            enTurno = medico?.enTurno ?: false,
            avisosNoLeidos = avisosNoLeidos ?: 0,
            vista = vista.orEmpty(),
            fecha = fecha.orEmpty(),
            desde = desde.orEmpty(),
            hasta = hasta.orEmpty(),
            total = resumen?.total ?: 0,
            pendientes = resumen?.pendientes ?: 0,
            atendidas = resumen?.atendidas ?: 0,
            teleconsultas = resumen?.teleconsultas ?: 0,
            citas = items.orEmpty().map { it.toDomain() }
        )
    }
}

data class MedicoAgendaDto(
    val medicoId: String?,
    val nombresCompletos: String?,
    val fotoUrl: String?,
    val especialidadNombre: String?,
    val enTurno: Boolean?
)

data class ResumenAgendaDto(
    val total: Int?,
    val pendientes: Int?,
    val atendidas: Int?,
    val teleconsultas: Int?
)
