package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12_horarios

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Horarios
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno

data class P12HorariosUiState(
    val horarios: Horarios? = null,
    val diaSemana: Int = 1,
    val horaInicio: String = "08:00",
    val horaFin: String = "12:00",
    val modalidad: String = "PRESENCIAL",
    val duracion: Int = 30,
    val errorFormulario: String? = null,
    val turnoAEliminar: Turno? = null,
    val mostrarBloqueo: Boolean = false,
    val isLoading: Boolean = false,
    val guardando: Boolean = false
)
