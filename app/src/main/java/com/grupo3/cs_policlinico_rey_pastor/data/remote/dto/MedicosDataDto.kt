package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.ListaMedicos

data class MedicosDataDto(
    val total: Int?,
    val items: List<MedicoDto>?
) {
    fun toDomain(): ListaMedicos {
        val medicos = items.orEmpty().map { it.toDomain() }
        return ListaMedicos(total = total ?: medicos.size, medicos = medicos)
    }
}
