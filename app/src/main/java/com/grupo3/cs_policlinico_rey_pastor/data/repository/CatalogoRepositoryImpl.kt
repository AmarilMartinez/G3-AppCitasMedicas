package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Disponibilidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Especialidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ListaMedicos
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CatalogoRepository
import javax.inject.Inject

class CatalogoRepositoryImpl @Inject constructor(private val api: CitaSmartApi) : CatalogoRepository {
    override suspend fun getEspecialidades(modalidad: String?): Result<List<Especialidad>> = runCatching {
        llamarApi { api.getEspecialidades(modalidad) }.items.orEmpty().map { it.toDomain() }
    }

    override suspend fun getMedicos(especialidadId: String?, modalidad: String?, busqueda: String?): Result<ListaMedicos> = runCatching {
        llamarApi { api.getMedicos(especialidadId, modalidad, busqueda?.ifBlank { null }) }.toDomain()
    }

    override suspend fun getDisponibilidad(medicoId: String, modalidad: String, desde: String?, hasta: String?): Result<Disponibilidad> = runCatching {
        llamarApi { api.getDisponibilidad(medicoId, modalidad, desde, hasta) }.toDomain()
    }
}
