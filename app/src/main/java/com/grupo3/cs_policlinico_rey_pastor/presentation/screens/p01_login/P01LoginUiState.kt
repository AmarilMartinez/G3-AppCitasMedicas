package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01_login

data class P01LoginUiState(
    val usuario: String = "",
    val password: String = "",
    val error: String? = null,
    val isLoading: Boolean = false
)
