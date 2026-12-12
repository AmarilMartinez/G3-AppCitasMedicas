package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p08_avisos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Notificacion
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetCitasPendientesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetNotificacionesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.MarcarNotificacionLeidaUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.MarcarTodasLeidasUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.ContadorAvisos
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P08AvisosViewModel @Inject constructor(
    private val getNotificacionesUseCase: GetNotificacionesUseCase,
    private val marcarNotificacionLeidaUseCase: MarcarNotificacionLeidaUseCase,
    private val marcarTodasLeidasUseCase: MarcarTodasLeidasUseCase,
    private val getCitasPendientesUseCase: GetCitasPendientesUseCase,
    private val contadorAvisos: ContadorAvisos,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P08AvisosUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.avisos.isEmpty()) }
            getNotificacionesUseCase()
                .onSuccess { bandeja ->
                    _uiState.update { it.copy(avisos = bandeja.avisos, noLeidas = bandeja.noLeidas, isLoading = false) }
                    contadorAvisos.actualizar(bandeja.noLeidas)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }

    fun marcarLeido(aviso: Notificacion) {
        if (aviso.leido) return
        viewModelScope.launch {
            marcarNotificacionLeidaUseCase(aviso.id).onSuccess { noLeidas ->
                _uiState.update { estado ->
                    estado.copy(
                        avisos = estado.avisos.map { if (it.id == aviso.id) it.copy(leido = true) else it },
                        noLeidas = noLeidas
                    )
                }
                contadorAvisos.actualizar(noLeidas)
            }
        }
    }

    fun marcarTodo() {
        viewModelScope.launch {
            marcarTodasLeidasUseCase()
                .onSuccess { noLeidas ->
                    _uiState.update { estado ->
                        estado.copy(avisos = estado.avisos.map { it.copy(leido = true) }, noLeidas = noLeidas)
                    }
                    contadorAvisos.actualizar(noLeidas)
                }
                .onFailure { error -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty())) }
        }
    }

    fun reprogramar(aviso: Notificacion, onAbrir: (String, String, String) -> Unit) {
        marcarLeido(aviso)
        viewModelScope.launch {
            getCitasPendientesUseCase()
                .onSuccess { misCitas ->
                    val cita = misCitas.citas.firstOrNull { it.id == aviso.citaId }
                    if (cita != null) {
                        onAbrir(cita.medicoId, cita.modalidad, cita.id)
                    } else {
                        eventBus.sendEvent(UiEvent.mostrarMensaje("Esta cita ya no está pendiente"))
                    }
                }
                .onFailure { error -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty())) }
        }
    }
}
