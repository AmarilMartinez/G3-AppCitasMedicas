package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p06_mis_citas

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.MisCitas

data class P06MisCitasUiState(
    val misCitas: MisCitas? = null,
    val citaACancelar: Cita? = null,
    val telefonoFueraDePlazo: String? = null,
    val isLoading: Boolean = false
)
