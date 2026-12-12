package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Especialidad

data class EspecialidadDto(
    val especialidadId: String?,
    val nombre: String?,
    val modalidades: List<String>?,
    val precioReferencial: Double?,
    val consultorioDefault: String?,
    val indicacionesPrevias: String?
) {
    fun toDomain(): Especialidad {
        return Especialidad(
            id = especialidadId.orEmpty(),
            nombre = nombre.orEmpty(),
            modalidades = modalidades.orEmpty(),
            precioReferencial = precioReferencial ?: 0.0,
            consultorioDefault = consultorioDefault.orEmpty(),
            indicacionesPrevias = indicacionesPrevias.orEmpty()
        )
    }
}
