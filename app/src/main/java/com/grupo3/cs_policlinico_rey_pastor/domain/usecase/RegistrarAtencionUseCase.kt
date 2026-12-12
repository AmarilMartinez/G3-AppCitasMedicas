package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Atencion
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AgendaRepository
import javax.inject.Inject

class RegistrarAtencionUseCase @Inject constructor(private val repository: AgendaRepository) {
    suspend operator fun invoke(citaId: String, atencion: Atencion): Result<Cita> = repository.registrarAtencion(citaId, atencion)
}
