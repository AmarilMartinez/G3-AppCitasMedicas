package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01b_registro

data class P01bRegistroUiState(
    val dni: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val fechaNacimiento: String = "",
    val celular: String = "",
    val correo: String = "",
    val password: String = "",
    val consentimiento: Boolean = false,
    val errorDni: String? = null,
    val errorCelular: String? = null,
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val errorGeneral: String? = null,
    val dniRegistrado: Boolean = false,
    val isLoading: Boolean = false
)
