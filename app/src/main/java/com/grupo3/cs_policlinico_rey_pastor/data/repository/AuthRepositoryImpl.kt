package com.grupo3.cs_policlinico_rey_pastor.data.repository

import com.grupo3.cs_policlinico_rey_pastor.data.local.SessionManager
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.CitaSmartApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.api.llamarApi
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.LoginRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RecuperarRequestDto
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.RegistroRequestDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.CodigoRecuperacion
import com.grupo3.cs_policlinico_rey_pastor.domain.model.NuevoPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Sesion
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: CitaSmartApi,
    private val sessionManager: SessionManager
) : AuthRepository {
    override suspend fun login(usuario: String, password: String): Result<Sesion> = runCatching {
        val sesion = llamarApi { api.login(LoginRequestDto(usuario, password)) }.toDomain()
        sessionManager.guardarSesion(sesion)
        sesion
    }

    override suspend fun registrar(paciente: NuevoPaciente): Result<Sesion> = runCatching {
        val dto = RegistroRequestDto(
            dni = paciente.dni,
            nombres = paciente.nombres,
            apellidos = paciente.apellidos,
            fechaNacimiento = paciente.fechaNacimiento,
            celular = paciente.celular,
            correo = paciente.correo,
            password = paciente.password,
            consentimientoDatos = true
        )
        val sesion = llamarApi { api.registrar(dto) }.toDomain()
        sessionManager.guardarSesion(sesion)
        sesion
    }

    override suspend fun solicitarCodigo(usuario: String): Result<CodigoRecuperacion> = runCatching {
        llamarApi { api.recuperar(RecuperarRequestDto(usuario)) }.toDomain()
    }

    override suspend fun restablecerPassword(usuario: String, codigo: String, nuevaPassword: String): Result<String> = runCatching {
        llamarApi { api.recuperar(RecuperarRequestDto(usuario, codigo, nuevaPassword)) }.mensaje.orEmpty()
    }

    override fun cerrarSesion() {
        sessionManager.cerrarSesion()
    }
}
