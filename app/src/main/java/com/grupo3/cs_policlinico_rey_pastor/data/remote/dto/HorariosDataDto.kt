package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Bloqueo
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Horarios
import com.grupo3.cs_policlinico_rey_pastor.domain.model.PacienteAfectado
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno

data class HorariosDataDto(
    val turnos: List<TurnoDto>?,
    val bloqueos: List<BloqueoDto>?
) {
    fun toDomain(): Horarios {
        return Horarios(
            turnos = turnos.orEmpty().map { it.toDomain() },
            bloqueos = bloqueos.orEmpty().map { it.toDomain() }
        )
    }
}

data class TurnoDto(
    val id: String?,
    val diaSemana: Int?,
    val diaNombre: String?,
    val horaInicio: String?,
    val horaFin: String?,
    val modalidad: String?,
    val duracionMinutos: Int?,
    val consultorio: String?
) {
    fun toDomain(): Turno {
        return Turno(
            id = id.orEmpty(),
            diaSemana = diaSemana ?: 0,
            diaNombre = diaNombre.orEmpty(),
            horaInicio = horaInicio.orEmpty(),
            horaFin = horaFin.orEmpty(),
            modalidad = modalidad.orEmpty(),
            duracionMinutos = duracionMinutos ?: 0,
            consultorio = consultorio
        )
    }
}

data class BloqueoDto(
    val id: String?,
    val fecha: String?,
    val motivo: String?,
    val citasAfectadas: Int?,
    val pacientes: List<PacienteAfectadoDto>?
) {
    fun toDomain(): Bloqueo {
        return Bloqueo(
            id = id.orEmpty(),
            fecha = fecha.orEmpty(),
            motivo = motivo.orEmpty(),
            citasAfectadas = citasAfectadas ?: 0,
            pacientes = pacientes.orEmpty().map { it.toDomain() }
        )
    }
}

data class PacienteAfectadoDto(
    val citaId: String?,
    val hora: String?,
    val pacienteNombre: String?
) {
    fun toDomain(): PacienteAfectado {
        return PacienteAfectado(
            citaId = citaId.orEmpty(),
            hora = hora.orEmpty(),
            pacienteNombre = pacienteNombre.orEmpty()
        )
    }
}
