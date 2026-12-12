package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Medico

data class MedicoDto(
    val medicoId: String?,
    val nombresCompletos: String?,
    val especialidadId: String?,
    val especialidadNombre: String?,
    val fotoUrl: String?,
    val modalidades: List<String>?,
    val diasAtencionResumen: String?,
    val conCupos: Boolean?,
    val proximaFechaDisponible: String?
) {
    fun toDomain(): Medico {
        return Medico(
            id = medicoId.orEmpty(),
            nombresCompletos = nombresCompletos.orEmpty(),
            especialidadId = especialidadId.orEmpty(),
            especialidadNombre = especialidadNombre.orEmpty(),
            fotoUrl = fotoUrl.orEmpty(),
            modalidades = modalidades.orEmpty(),
            diasAtencionResumen = diasAtencionResumen.orEmpty(),
            conCupos = conCupos ?: false,
            proximaFechaDisponible = proximaFechaDisponible
        )
    }
}
