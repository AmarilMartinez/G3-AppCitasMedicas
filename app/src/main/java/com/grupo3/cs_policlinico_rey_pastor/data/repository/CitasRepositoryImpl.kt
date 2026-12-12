package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.ActualizarCitaRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CrearCitaRequestDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.MisCitas
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CitasRepository
import javax.inject.Inject

class CitasRepositoryImpl @Inject constructor(private val api: CitaSmartApi) : CitasRepository {
    override suspend fun reservarCita(medicoId: String, modalidad: String, fecha: String, hora: String, motivo: String?): Result<Cita> = runCatching {
        val dto = CrearCitaRequestDto(medicoId, modalidad, fecha, hora, motivo?.ifBlank { null })
        llamarApi { api.crearCita(dto) }.toDomain()
    }

    override suspend fun getCitasPendientes(): Result<MisCitas> = runCatching {
        llamarApi { api.getCitas("pendientes", null, null, null) }.toDomain()
    }

    override suspend fun getHistorial(especialidadId: String?, desde: String?, hasta: String?): Result<MisCitas> = runCatching {
        llamarApi { api.getCitas("historial", especialidadId, desde, hasta) }.toDomain()
    }

    override suspend fun reprogramarCita(citaId: String, fecha: String, hora: String): Result<Cita> = runCatching {
        llamarApi { api.actualizarCita(citaId, ActualizarCitaRequestDto("reprogramar", fecha, hora)) }.toDomain()
    }

    override suspend fun cancelarCita(citaId: String): Result<Cita> = runCatching {
        llamarApi { api.actualizarCita(citaId, ActualizarCitaRequestDto("cancelar")) }.toDomain()
    }
}
