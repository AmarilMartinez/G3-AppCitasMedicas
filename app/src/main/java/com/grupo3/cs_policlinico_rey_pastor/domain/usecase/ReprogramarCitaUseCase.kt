package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import javax.inject.Inject

class ReprogramarCitaUseCase @Inject constructor(private val repository: CitasRepository) {
    suspend operator fun invoke(citaId: String, fecha: String, hora: String): Result<Cita> = repository.reprogramarCita(citaId, fecha, hora)
}
