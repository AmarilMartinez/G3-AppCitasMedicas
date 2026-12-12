package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.ActualizarPerfilRequestDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.PerfilRepository
import javax.inject.Inject

class PerfilRepositoryImpl @Inject constructor(private val api: CitaSmartApi) : PerfilRepository {
    override suspend fun getPerfil(): Result<Perfil> = runCatching {
        llamarApi { api.getPerfil() }.toDomain()
    }

    override suspend fun actualizarPerfil(celular: String, correo: String): Result<Perfil> = runCatching {
        llamarApi { api.actualizarPerfil(ActualizarPerfilRequestDto(celular, correo)) }.toDomain()
    }
}
