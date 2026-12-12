package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p09_agenda

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Agenda
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Notificacion
import java.time.LocalDate

data class P09AgendaUiState(
    val vista: String = "dia",
    val fecha: LocalDate = LocalDate.now(),
    val agenda: Agenda? = null,
    val aviso: Notificacion? = null,
    val isLoading: Boolean = false
)
