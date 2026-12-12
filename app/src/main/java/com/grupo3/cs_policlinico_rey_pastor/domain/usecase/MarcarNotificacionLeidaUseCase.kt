package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.repository.NotificacionesRepository
import javax.inject.Inject

class MarcarNotificacionLeidaUseCase @Inject constructor(private val repository: NotificacionesRepository) {
    suspend operator fun invoke(id: String): Result<Int> = repository.marcarLeida(id)
}
