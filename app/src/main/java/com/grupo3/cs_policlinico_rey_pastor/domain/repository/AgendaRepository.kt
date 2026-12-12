package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Agenda
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Atencion
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.FichaPaciente

interface AgendaRepository {
    suspend fun getAgenda(fecha: String?, vista: String): Result<Agenda>
    suspend fun getFicha(pacienteId: String, citaId: String): Result<FichaPaciente>
    suspend fun registrarAtencion(citaId: String, atencion: Atencion): Result<Cita>
    suspend fun marcarNoAsistio(citaId: String): Result<Cita>
}
