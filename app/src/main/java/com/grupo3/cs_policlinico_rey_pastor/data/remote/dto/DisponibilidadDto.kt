package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.DiaDisponible
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Disponibilidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.HorarioLibre

data class DisponibilidadDto(
    val medico: MedicoDto?,
    val especialidad: EspecialidadDto?,
    val modalidad: String?,
    val hoy: String?,
    val proximaFechaDisponible: String?,
    val dias: List<DiaDto>?
) {
    fun toDomain(): Disponibilidad {
        val medicoDominio = medico?.toDomain()
            ?: MedicoDto(null, null, null, null, null, null, null, null, null).toDomain()
        return Disponibilidad(
            medico = medicoDominio,
            precioReferencial = especialidad?.precioReferencial ?: 0.0,
            indicacionesPrevias = especialidad?.indicacionesPrevias.orEmpty(),
            modalidad = modalidad.orEmpty(),
            hoy = hoy.orEmpty(),
            proximaFechaDisponible = proximaFechaDisponible,
            dias = dias.orEmpty().map { it.toDomain() }
        )
    }
}

data class DiaDto(
    val fecha: String?,
    val estado: String?,
    val cuposLibres: Int?,
    val horarios: List<HorarioLibreDto>?
) {
    fun toDomain(): DiaDisponible {
        return DiaDisponible(
            fecha = fecha.orEmpty(),
            estado = estado.orEmpty(),
            cuposLibres = cuposLibres ?: 0,
            horarios = horarios.orEmpty().map { it.toDomain() }
        )
    }
}

data class HorarioLibreDto(
    val hora: String?,
    val modalidad: String?,
    val consultorio: String?,
    val duracionMinutos: Int?
) {
    fun toDomain(): HorarioLibre {
        return HorarioLibre(
            hora = hora.orEmpty(),
            modalidad = modalidad.orEmpty(),
            consultorio = consultorio,
            duracionMinutos = duracionMinutos ?: 0
        )
    }
}
