package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.MisCitas

interface CitasRepository {
    suspend fun reservarCita(medicoId: String, modalidad: String, fecha: String, hora: String, motivo: String?): Result<Cita>
    suspend fun getCitasPendientes(): Result<MisCitas>
    suspend fun getHistorial(especialidadId: String?, desde: String?, hasta: String?): Result<MisCitas>
    suspend fun reprogramarCita(citaId: String, fecha: String, hora: String): Result<Cita>
    suspend fun cancelarCita(citaId: String): Result<Cita>
}
