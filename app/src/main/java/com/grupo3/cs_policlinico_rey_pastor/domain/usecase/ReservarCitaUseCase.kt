package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import javax.inject.Inject

class ReservarCitaUseCase @Inject constructor(private val repository: CitasRepository) {
    suspend operator fun invoke(medicoId: String, modalidad: String, fecha: String, hora: String, motivo: String?): Result<Cita> = repository.reservarCita(medicoId, modalidad, fecha, hora, motivo)
}
