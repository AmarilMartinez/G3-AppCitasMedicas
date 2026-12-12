package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.CodigoRecuperacion
import com.grupo3.cs_policlinico_rey_pastor.domain.model.NuevoPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Sesion

interface AuthRepository {
    suspend fun login(usuario: String, password: String): Result<Sesion>
    suspend fun registrar(paciente: NuevoPaciente): Result<Sesion>
    suspend fun solicitarCodigo(usuario: String): Result<CodigoRecuperacion>
    suspend fun restablecerPassword(usuario: String, codigo: String, nuevaPassword: String): Result<String>
    fun cerrarSesion()
}
