package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Diagnostico

data class DiagnosticoDto(
    val codigo: String?,
    val descripcion: String?
) {
    fun toDomain(): Diagnostico {
        return Diagnostico(codigo = codigo.orEmpty(), descripcion = descripcion.orEmpty())
    }
}
