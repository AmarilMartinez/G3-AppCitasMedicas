package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.MisCitas
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import javax.inject.Inject

class GetCitasPendientesUseCase @Inject constructor(private val repository: CitasRepository) {
    suspend operator fun invoke(): Result<MisCitas> = repository.getCitasPendientes()
}
