package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Disponibilidad
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CatalogoRepository
import javax.inject.Inject

class GetDisponibilidadUseCase @Inject constructor(private val repository: CatalogoRepository) {
    suspend operator fun invoke(medicoId: String, modalidad: String, desde: String? = null, hasta: String? = null): Result<Disponibilidad> = repository.getDisponibilidad(medicoId, modalidad, desde, hasta)
}
