package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p13_perfil

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil

data class P13PerfilUiState(
    val perfil: Perfil? = null,
    val celular: String = "",
    val correo: String = "",
    val errorCelular: String? = null,
    val errorCorreo: String? = null,
    val confirmarSalida: Boolean = false,
    val isLoading: Boolean = false,
    val guardando: Boolean = false
)
