package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.BandejaNotificaciones

interface NotificacionesRepository {
    suspend fun getNotificaciones(): Result<BandejaNotificaciones>
    suspend fun marcarLeida(id: String): Result<Int>
    suspend fun marcarTodasLeidas(): Result<Int>
}
