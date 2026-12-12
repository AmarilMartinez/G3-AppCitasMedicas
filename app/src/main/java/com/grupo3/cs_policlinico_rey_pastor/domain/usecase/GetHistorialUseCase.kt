package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.MisCitas
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import javax.inject.Inject

class GetHistorialUseCase @Inject constructor(private val repository: CitasRepository) {
    suspend operator fun invoke(especialidadId: String?, desde: String?, hasta: String?): Result<MisCitas> = repository.getHistorial(especialidadId, desde, hasta)
}
