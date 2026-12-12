package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CrearBloqueoRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.CrearTurnoRequestDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Bloqueo
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Horarios
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.HorariosRepository
import javax.inject.Inject

class HorariosRepositoryImpl @Inject constructor(private val api: CitaSmartApi) : HorariosRepository {
    override suspend fun getHorarios(): Result<Horarios> = runCatching {
        llamarApi { api.getHorarios() }.toDomain()
    }

    override suspend fun agregarTurno(diaSemana: Int, horaInicio: String, horaFin: String, modalidad: String, duracionMinutos: Int): Result<Turno> = runCatching {
        val dto = CrearTurnoRequestDto(diaSemana, horaInicio, horaFin, modalidad, duracionMinutos)
        llamarApi { api.crearTurno(dto) }.toDomain()
    }

    override suspend fun bloquearFecha(fecha: String, motivo: String): Result<Bloqueo> = runCatching {
        llamarApi { api.crearBloqueo(CrearBloqueoRequestDto(fecha, motivo)) }.toDomain()
    }

    override suspend fun eliminarTurno(turnoId: String): Result<Unit> = runCatching {
        llamarApi { api.eliminarTurno(turnoId) }
        Unit
    }
}
