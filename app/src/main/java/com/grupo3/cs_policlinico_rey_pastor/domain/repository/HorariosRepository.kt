package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Bloqueo
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Horarios
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno

interface HorariosRepository {
    suspend fun getHorarios(): Result<Horarios>
    suspend fun agregarTurno(diaSemana: Int, horaInicio: String, horaFin: String, modalidad: String, duracionMinutos: Int): Result<Turno>
    suspend fun bloquearFecha(fecha: String, motivo: String): Result<Bloqueo>
    suspend fun eliminarTurno(turnoId: String): Result<Unit>
}
