package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.PerfilRepository
import javax.inject.Inject

class ActualizarPerfilUseCase @Inject constructor(private val repository: PerfilRepository) {
    suspend operator fun invoke(celular: String, correo: String): Result<Perfil> = repository.actualizarPerfil(celular, correo)
}
