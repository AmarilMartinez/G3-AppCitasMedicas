package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil

interface PerfilRepository {
    suspend fun getPerfil(): Result<Perfil>
    suspend fun actualizarPerfil(celular: String, correo: String): Result<Perfil>
}
