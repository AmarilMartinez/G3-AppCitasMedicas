package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p11_atencion

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Diagnostico

data class P11AtencionUiState(
    val pacienteNombre: String = "",
    val pacienteDetalle: String = "",
    val presion: String = "",
    val pulso: String = "",
    val peso: String = "",
    val busqueda: String = "",
    val resultados: List<Diagnostico> = emptyList(),
    val diagnosticos: List<Diagnostico> = emptyList(),
    val observaciones: String = "",
    val indicaciones: String = "",
    val error: String? = null,
    val guardando: Boolean = false
)
