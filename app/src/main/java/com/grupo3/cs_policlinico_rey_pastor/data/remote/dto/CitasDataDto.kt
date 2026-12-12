package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.MisCitas

data class CitasDataDto(
    val pacienteId: String?,
    val pacienteNombre: String?,
    val hoy: String?,
    val telefonoPoliclinico: String?,
    val proxima: CitaDto?,
    val items: List<CitaDto>?
) {
    fun toDomain(): MisCitas {
        return MisCitas(
            pacienteId = pacienteId.orEmpty(),
            pacienteNombre = pacienteNombre.orEmpty(),
            hoy = hoy.orEmpty(),
            telefonoPoliclinico = telefonoPoliclinico.orEmpty(),
            proxima = proxima?.toDomain(),
            citas = items.orEmpty().map { it.toDomain() }
        )
    }
}
