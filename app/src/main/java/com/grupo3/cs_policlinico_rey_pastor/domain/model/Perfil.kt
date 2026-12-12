package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Perfil(
    val rol: String,
    val dni: String,
    val nombres: String,
    val apellidos: String,
    val nombresCompletos: String,
    val fechaNacimiento: String,
    val edad: Int,
    val historiaClinicaNro: String,
    val cmp: String,
    val especialidadNombre: String,
    val fotoUrl: String,
    val celular: String,
    val correo: String
)
