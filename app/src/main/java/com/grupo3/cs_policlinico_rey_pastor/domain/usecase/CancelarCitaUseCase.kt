package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import javax.inject.Inject

class CancelarCitaUseCase @Inject constructor(private val repository: CitasRepository) {
    suspend operator fun invoke(citaId: String): Result<Cita> = repository.cancelarCita(citaId)
}
