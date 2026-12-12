package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.NuevoPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Sesion
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AuthRepository
import javax.inject.Inject

class RegistrarPacienteUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(paciente: NuevoPaciente): Result<Sesion> = repository.registrar(paciente)
}
