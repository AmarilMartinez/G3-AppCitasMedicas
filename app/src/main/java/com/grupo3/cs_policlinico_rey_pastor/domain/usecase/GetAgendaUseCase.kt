package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Agenda
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AgendaRepository
import javax.inject.Inject

class GetAgendaUseCase @Inject constructor(private val repository: AgendaRepository) {
    suspend operator fun invoke(fecha: String?, vista: String): Result<Agenda> = repository.getAgenda(fecha, vista)
}
