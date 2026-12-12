package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p09_agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetAgendaUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetNotificacionesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.MarcarTodasLeidasUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class P09AgendaViewModel @Inject constructor(
    private val getAgendaUseCase: GetAgendaUseCase,
    private val getNotificacionesUseCase: GetNotificacionesUseCase,
    private val marcarTodasLeidasUseCase: MarcarTodasLeidasUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P09AgendaUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getAgendaUseCase(s.fecha.toString(), s.vista)
                .onSuccess { agenda ->
                    _uiState.update { it.copy(agenda = agenda, isLoading = false) }
                    if (agenda.avisosNoLeidos > 0) cargarAviso() else _uiState.update { it.copy(aviso = null) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }

    private suspend fun cargarAviso() {
        getNotificacionesUseCase().onSuccess { bandeja ->
            _uiState.update { it.copy(aviso = bandeja.avisos.firstOrNull { aviso -> !aviso.leido }) }
        }
    }

    fun cambiarVista(vista: String) {
        _uiState.update { it.copy(vista = vista) }
        cargar()
    }

    fun moverFecha(pasos: Long) {
        _uiState.update {
            val nueva = if (it.vista == "semana") it.fecha.plusWeeks(pasos) else it.fecha.plusDays(pasos)
            it.copy(fecha = nueva)
        }
        cargar()
    }

    fun irAHoy() {
        _uiState.update { it.copy(fecha = LocalDate.now()) }
        cargar()
    }

    fun cerrarAviso() {
        _uiState.update { it.copy(aviso = null) }
        viewModelScope.launch { marcarTodasLeidasUseCase() }
    }
}
