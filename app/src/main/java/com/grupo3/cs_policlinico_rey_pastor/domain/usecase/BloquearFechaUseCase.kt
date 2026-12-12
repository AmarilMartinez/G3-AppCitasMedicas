package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Bloqueo
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.HorariosRepository
import javax.inject.Inject

class BloquearFechaUseCase @Inject constructor(private val repository: HorariosRepository) {
    suspend operator fun invoke(fecha: String, motivo: String): Result<Bloqueo> = repository.bloquearFecha(fecha, motivo)
}
