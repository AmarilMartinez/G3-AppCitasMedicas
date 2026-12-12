package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Horarios
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.HorariosRepository
import javax.inject.Inject

class GetHorariosUseCase @Inject constructor(private val repository: HorariosRepository) {
    suspend operator fun invoke(): Result<Horarios> = repository.getHorarios()
}
