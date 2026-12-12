package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita

data class CitaDto(
    val citaId: String?,
    val pacienteId: String?,
    val pacienteNombre: String?,
    val pacienteEdad: Int?,
    val medicoId: String?,
    val medicoNombre: String?,
    val especialidadId: String?,
    val especialidadNombre: String?,
    val fecha: String?,
    val hora: String?,
    val fechaHoraIso: String?,
    val modalidad: String?,
    val duracionMinutos: Int?,
    val precioReferencial: Double?,
    val motivoConsulta: String?,
    val estado: String?,
    val reprogramaciones: Int?,
    val consultorio: String?,
    val enlaceTeleconsulta: String?,
    val minutosParaInicio: Int?,
    val terminada: Boolean?,
    val diasRestantes: Int?,
    val puedeModificar: Boolean?,
    val puedeUnirse: Boolean?,
    val puedeAtender: Boolean?,
    val puedeMarcarNoAsistio: Boolean?,
    val indicacionesPrevias: String?,
    val indicaciones: String?,
    val diagnosticosCie10: List<DiagnosticoDto>?
) {
    fun toDomain(): Cita {
        return Cita(
            id = citaId.orEmpty(),
            pacienteId = pacienteId.orEmpty(),
            pacienteNombre = pacienteNombre.orEmpty(),
            pacienteEdad = pacienteEdad ?: 0,
            medicoId = medicoId.orEmpty(),
            medicoNombre = medicoNombre.orEmpty(),
            especialidadId = especialidadId.orEmpty(),
            especialidadNombre = especialidadNombre.orEmpty(),
            fecha = fecha.orEmpty(),
            hora = hora.orEmpty(),
            fechaHoraIso = fechaHoraIso.orEmpty(),
            modalidad = modalidad.orEmpty(),
            duracionMinutos = duracionMinutos ?: 0,
            precioReferencial = precioReferencial ?: 0.0,
            motivoConsulta = motivoConsulta.orEmpty(),
            estado = estado.orEmpty(),
            reprogramaciones = reprogramaciones ?: 0,
            consultorio = consultorio,
            enlaceTeleconsulta = enlaceTeleconsulta,
            minutosParaInicio = minutosParaInicio ?: 0,
            terminada = terminada ?: false,
            diasRestantes = diasRestantes ?: 0,
            puedeModificar = puedeModificar ?: false,
            puedeUnirse = puedeUnirse ?: false,
            puedeAtender = puedeAtender ?: false,
            puedeMarcarNoAsistio = puedeMarcarNoAsistio ?: false,
            indicacionesPrevias = indicacionesPrevias.orEmpty(),
            indicaciones = indicaciones.orEmpty(),
            diagnosticos = diagnosticosCie10.orEmpty().map { it.toDomain() }
        )
    }
}
