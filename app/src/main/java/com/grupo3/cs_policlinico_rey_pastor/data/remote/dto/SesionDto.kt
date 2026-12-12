package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Sesion

data class SesionDto(
    val token: String?,
    val expiraEn: String?,
    val usuario: UsuarioDto?
) {
    fun toDomain(): Sesion {
        return Sesion(
            token = token.orEmpty(),
            rol = usuario?.rol.orEmpty(),
            usuarioId = usuario?.usuarioId.orEmpty(),
            nombreMostrar = usuario?.nombreMostrar.orEmpty()
        )
    }
}

data class UsuarioDto(
    val usuarioId: String?,
    val rol: String?,
    val nombreMostrar: String?
)
