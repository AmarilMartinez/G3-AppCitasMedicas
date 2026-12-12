package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AuthRepository
import javax.inject.Inject

class RestablecerPasswordUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(usuario: String, codigo: String, nuevaPassword: String): Result<String> = repository.restablecerPassword(usuario, codigo, nuevaPassword)
}
