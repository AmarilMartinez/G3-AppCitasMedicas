package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

data class RecuperarRequestDto(
    val usuario: String,
    val codigo: String? = null,
    val nuevaPassword: String? = null
)
