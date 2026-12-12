package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Notificacion(
    val id: String,
    val tipo: String,
    val titulo: String,
    val mensaje: String,
    val citaId: String?,
    val enlaceAccion: String?,
    val leido: Boolean,
    val fecha: String
)
