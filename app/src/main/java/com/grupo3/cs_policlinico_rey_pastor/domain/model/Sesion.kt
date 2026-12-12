package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Sesion(
    val token: String,
    val rol: String,
    val usuarioId: String,
    val nombreMostrar: String
)
