package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class Especialidad(
    val id: String,
    val nombre: String,
    val modalidades: List<String>,
    val precioReferencial: Double,
    val consultorioDefault: String,
    val indicacionesPrevias: String
)
