package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p10_ficha

import com.grupo3.cs_policlinico_rey_pastor.domain.model.FichaPaciente

data class P10FichaUiState(
    val ficha: FichaPaciente? = null,
    val confirmarNoAsistio: Boolean = false,
    val isLoading: Boolean = false,
    val enviando: Boolean = false
)
