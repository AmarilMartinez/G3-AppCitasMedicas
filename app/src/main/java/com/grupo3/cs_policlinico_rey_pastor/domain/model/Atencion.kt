package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Atencion(
    val resultado: String,
    val presion: String,
    val pulso: Int?,
    val peso: Double?,
    val diagnosticos: List<Diagnostico>,
    val observaciones: String,
    val indicacionesReceta: String
)
