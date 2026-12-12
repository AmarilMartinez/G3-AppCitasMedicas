package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Atencion

data class AtencionDto(
    val resultado: String?,
    val triaje: TriajeDto?,
    val diagnosticosCie10: List<DiagnosticoDto>?,
    val observacionesConsulta: String?,
    val indicacionesReceta: String?
) {
    fun toDomain(): Atencion {
        return Atencion(
            resultado = resultado.orEmpty(),
            presion = triaje?.presion.orEmpty(),
            pulso = triaje?.pulso,
            peso = triaje?.peso,
            diagnosticos = diagnosticosCie10.orEmpty().map { it.toDomain() },
            observaciones = observacionesConsulta.orEmpty(),
            indicacionesReceta = indicacionesReceta.orEmpty()
        )
    }
}

data class TriajeDto(
    val presion: String?,
    val pulso: Int?,
    val peso: Double?
)
