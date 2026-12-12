package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.HorariosRepository
import javax.inject.Inject

class AgregarTurnoUseCase @Inject constructor(private val repository: HorariosRepository) {
    suspend operator fun invoke(diaSemana: Int, horaInicio: String, horaFin: String, modalidad: String, duracionMinutos: Int): Result<Turno> = repository.agregarTurno(diaSemana, horaInicio, horaFin, modalidad, duracionMinutos)
}
