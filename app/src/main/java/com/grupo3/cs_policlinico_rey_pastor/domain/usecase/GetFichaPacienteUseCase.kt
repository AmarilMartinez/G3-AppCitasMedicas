package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.FichaPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AgendaRepository
import javax.inject.Inject

class GetFichaPacienteUseCase @Inject constructor(private val repository: AgendaRepository) {
    suspend operator fun invoke(pacienteId: String, citaId: String): Result<FichaPaciente> = repository.getFicha(pacienteId, citaId)
}
