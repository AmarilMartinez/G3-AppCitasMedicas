package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p03_medicos

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Especialidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Medico

data class P03MedicosUiState(
    val modalidad: String = "PRESENCIAL",
    val busqueda: String = "",
    val especialidades: List<Especialidad> = emptyList(),
    val especialidadId: String? = null,
    val medicos: List<Medico> = emptyList(),
    val total: Int = 0,
    val isLoading: Boolean = false
)
