package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01c_recuperar

data class P01cRecuperarUiState(
    val usuario: String = "",
    val codigo: String = "",
    val nuevaPassword: String = "",
    val codigoEnviado: Boolean = false,
    val mensaje: String? = null,
    val codigoDemo: String? = null,
    val error: String? = null,
    val isLoading: Boolean = false
)
