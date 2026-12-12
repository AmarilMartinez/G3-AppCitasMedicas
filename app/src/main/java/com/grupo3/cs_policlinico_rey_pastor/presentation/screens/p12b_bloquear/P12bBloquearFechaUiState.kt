package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12b_bloquear

data class P12bBloquearFechaUiState(
    val fecha: String = "",
    val motivo: String = "",
    val error: String? = null,
    val isLoading: Boolean = false
)
