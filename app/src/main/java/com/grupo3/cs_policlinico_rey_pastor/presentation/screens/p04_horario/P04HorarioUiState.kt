package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p04_horario

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Disponibilidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.HorarioLibre
import java.time.YearMonth

data class P04HorarioUiState(
    val disponibilidad: Disponibilidad? = null,
    val mes: YearMonth = YearMonth.now(),
    val fechaSeleccionada: String? = null,
    val horarioSeleccionado: HorarioLibre? = null,
    val modoReprogramar: Boolean = false,
    val telefonoPoliclinico: String? = null,
    val isLoading: Boolean = false,
    val enviando: Boolean = false
)
