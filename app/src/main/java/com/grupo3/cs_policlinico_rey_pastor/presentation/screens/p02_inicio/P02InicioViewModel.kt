package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p02_inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetCitasPendientesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetNotificacionesUseCase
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
class P02InicioViewModel @Inject constructor(
    private val getCitasPendientesUseCase: GetCitasPendientesUseCase,
    private val getNotificacionesUseCase: GetNotificacionesUseCase,
    private val contadorAvisos: ContadorAvisos,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P02InicioUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.nombre.isBlank()) }
            getCitasPendientesUseCase()
                .onSuccess { misCitas ->
                    _uiState.update {
                        it.copy(
                            nombre = misCitas.pacienteNombre.substringBefore(" "),
                            proxima = misCitas.proxima,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
            getNotificacionesUseCase().onSuccess { contadorAvisos.actualizar(it.noLeidas) }
        }
    }
}
