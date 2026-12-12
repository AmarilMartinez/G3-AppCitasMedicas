package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p08_avisos

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Notificacion

data class P08AvisosUiState(
    val avisos: List<Notificacion> = emptyList(),
    val noLeidas: Int = 0,
    val isLoading: Boolean = false
)
