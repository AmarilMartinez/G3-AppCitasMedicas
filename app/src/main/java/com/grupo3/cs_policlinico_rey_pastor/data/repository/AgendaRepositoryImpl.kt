package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.MENSAJE_GENERICO
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.DiagnosticoDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RegistrarAtencionRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.TriajeDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Agenda
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Atencion
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.model.FichaPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AgendaRepository
import javax.inject.Inject

class AgendaRepositoryImpl @Inject constructor(private val api: CitaSmartApi) : AgendaRepository {
    override suspend fun getAgenda(fecha: String?, vista: String): Result<Agenda> = runCatching {
        llamarApi { api.getAgenda(fecha, vista) }.toDomain()
    }

    override suspend fun getFicha(pacienteId: String, citaId: String): Result<FichaPaciente> = runCatching {
        llamarApi { api.getFicha(pacienteId, citaId) }.toDomain() ?: throw ErrorApi(null, MENSAJE_GENERICO)
    }

    override suspend fun registrarAtencion(citaId: String, atencion: Atencion): Result<Cita> = runCatching {
        val dto = RegistrarAtencionRequestDto(
            resultado = "ATENDIDA",
            triaje = TriajeDto(atencion.presion, atencion.pulso, atencion.peso),
            diagnosticosCie10 = atencion.diagnosticos.map { DiagnosticoDto(it.codigo, it.descripcion) },
            observacionesConsulta = atencion.observaciones,
            indicacionesReceta = atencion.indicacionesReceta
        )
        val respuesta = llamarApi { api.registrarAtencion(citaId, dto) }
        respuesta.cita?.toDomain() ?: throw ErrorApi(null, MENSAJE_GENERICO)
    }

    override suspend fun marcarNoAsistio(citaId: String): Result<Cita> = runCatching {
        val respuesta = llamarApi { api.registrarAtencion(citaId, RegistrarAtencionRequestDto(resultado = "NO_ASISTIO")) }
        respuesta.cita?.toDomain() ?: throw ErrorApi(null, MENSAJE_GENERICO)
    }
}
