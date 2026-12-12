package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p07_historial

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Especialidad

data class P07HistorialUiState(
    val especialidades: List<Especialidad> = emptyList(),
    val especialidadId: String? = null,
    val desde: String = "",
    val hasta: String = "",
    val citas: List<Cita> = emptyList(),
    val expandidas: Set<String> = emptySet(),
    val isLoading: Boolean = false
)
