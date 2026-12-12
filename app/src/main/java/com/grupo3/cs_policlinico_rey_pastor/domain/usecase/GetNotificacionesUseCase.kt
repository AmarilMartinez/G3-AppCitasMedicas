package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.BandejaNotificaciones
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.NotificacionesRepository
import javax.inject.Inject

class GetNotificacionesUseCase @Inject constructor(private val repository: NotificacionesRepository) {
    suspend operator fun invoke(): Result<BandejaNotificaciones> = repository.getNotificaciones()
}
