package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.MarcarNotificacionRequestDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.BandejaNotificaciones
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.NotificacionesRepository
import javax.inject.Inject

class NotificacionesRepositoryImpl @Inject constructor(private val api: CitaSmartApi) : NotificacionesRepository {
    override suspend fun getNotificaciones(): Result<BandejaNotificaciones> = runCatching {
        llamarApi { api.getNotificaciones() }.toDomain()
    }

    override suspend fun marcarLeida(id: String): Result<Int> = runCatching {
        llamarApi { api.marcarNotificaciones(MarcarNotificacionRequestDto(id = id)) }.noLeidas ?: 0
    }

    override suspend fun marcarTodasLeidas(): Result<Int> = runCatching {
        llamarApi { api.marcarNotificaciones(MarcarNotificacionRequestDto(todas = true)) }.noLeidas ?: 0
    }
}
