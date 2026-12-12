package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p02_inicio

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita

data class P02InicioUiState(
    val nombre: String = "",
    val proxima: Cita? = null,
    val isLoading: Boolean = false
)
