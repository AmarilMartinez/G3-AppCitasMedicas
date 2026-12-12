package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AgendaRepository
import javax.inject.Inject

class MarcarNoAsistioUseCase @Inject constructor(private val repository: AgendaRepository) {
    suspend operator fun invoke(citaId: String): Result<Cita> = repository.marcarNoAsistio(citaId)
}
