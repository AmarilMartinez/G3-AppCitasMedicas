package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.repository.HorariosRepository
import javax.inject.Inject

class EliminarTurnoUseCase @Inject constructor(private val repository: HorariosRepository) {
    suspend operator fun invoke(turnoId: String): Result<Unit> = repository.eliminarTurno(turnoId)
}
