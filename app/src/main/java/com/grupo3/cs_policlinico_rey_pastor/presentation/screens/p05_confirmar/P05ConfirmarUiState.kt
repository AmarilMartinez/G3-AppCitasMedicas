package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p05_confirmar

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita

data class P05ConfirmarUiState(
    val medicoId: String = "",
    val medicoNombre: String = "",
    val especialidad: String = "",
    val modalidad: String = "",
    val fecha: String = "",
    val hora: String = "",
    val precio: Double = 0.0,
    val consultorio: String = "",
    val indicaciones: String = "",
    val motivo: String = "",
    val citaReservada: Cita? = null,
    val citaDuplicadaId: String? = null,
    val isLoading: Boolean = false
)
