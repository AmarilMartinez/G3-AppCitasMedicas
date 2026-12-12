package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Notificacion

data class NotificacionDto(
    val id: String?,
    val tipo: String?,
    val titulo: String?,
    val mensaje: String?,
    val citaId: String?,
    val enlaceAccion: String?,
    val leido: Boolean?,
    val fecha: String?
) {
    fun toDomain(): Notificacion {
        return Notificacion(
            id = id.orEmpty(),
            tipo = tipo.orEmpty(),
            titulo = titulo.orEmpty(),
            mensaje = mensaje.orEmpty(),
            citaId = citaId,
            enlaceAccion = enlaceAccion,
            leido = leido ?: false,
            fecha = fecha.orEmpty()
        )
    }
}
