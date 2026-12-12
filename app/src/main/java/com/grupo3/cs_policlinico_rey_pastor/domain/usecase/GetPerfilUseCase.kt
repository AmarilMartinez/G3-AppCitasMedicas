package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.PerfilRepository
import javax.inject.Inject

class GetPerfilUseCase @Inject constructor(private val repository: PerfilRepository) {
    suspend operator fun invoke(): Result<Perfil> = repository.getPerfil()
}
