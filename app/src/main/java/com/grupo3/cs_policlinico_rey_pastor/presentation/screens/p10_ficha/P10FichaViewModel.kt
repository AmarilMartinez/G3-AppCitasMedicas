package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p10_ficha

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetFichaPacienteUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.MarcarNoAsistioUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P10FichaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFichaPacienteUseCase: GetFichaPacienteUseCase,
    private val marcarNoAsistioUseCase: MarcarNoAsistioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val pacienteId: String = savedStateHandle["pacienteId"] ?: ""
    private val citaId: String = savedStateHandle["citaId"] ?: ""

    private val _uiState = MutableStateFlow(P10FichaUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar(onVolver: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.ficha == null) }
            getFichaPacienteUseCase(pacienteId, citaId)
                .onSuccess { ficha -> _uiState.update { it.copy(ficha = ficha, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                    val codigo = (error as? ErrorApi)?.codigo
                    if (codigo == "NO_ENCONTRADO" || codigo == "SIN_PERMISO") onVolver()
                }
        }
    }

    fun pedirNoAsistio(mostrar: Boolean) = _uiState.update { it.copy(confirmarNoAsistio = mostrar) }

    fun marcarNoAsistio(onExito: () -> Unit) {
        _uiState.update { it.copy(confirmarNoAsistio = false, enviando = true) }
        viewModelScope.launch {
            marcarNoAsistioUseCase(citaId)
                .onSuccess {
                    _uiState.update { it.copy(enviando = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Se registró que el paciente no asistió"))
                    onExito()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(enviando = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }
}
