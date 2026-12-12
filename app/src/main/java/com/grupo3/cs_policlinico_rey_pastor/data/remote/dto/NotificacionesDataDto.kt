package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.BandejaNotificaciones

data class NotificacionesDataDto(
    val items: List<NotificacionDto>?,
    val noLeidas: Int?
) {
    fun toDomain(): BandejaNotificaciones {
        return BandejaNotificaciones(
            avisos = items.orEmpty().map { it.toDomain() },
            noLeidas = noLeidas ?: 0
        )
    }
}
