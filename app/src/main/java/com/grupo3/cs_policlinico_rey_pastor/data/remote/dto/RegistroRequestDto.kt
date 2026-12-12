package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class RegistroRequestDto(
    val dni: String,
    val nombres: String,
    val apellidos: String,
    val fechaNacimiento: String,
    val celular: String,
    val correo: String,
    val password: String,
    val consentimientoDatos: Boolean
)
