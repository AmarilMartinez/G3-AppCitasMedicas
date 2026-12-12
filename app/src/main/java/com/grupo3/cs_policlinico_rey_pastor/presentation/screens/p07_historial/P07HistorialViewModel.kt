package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p07_historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetEspecialidadesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetHistorialUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P07HistorialViewModel @Inject constructor(
    private val getEspecialidadesUseCase: GetEspecialidadesUseCase,
    private val getHistorialUseCase: GetHistorialUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P07HistorialUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getEspecialidadesUseCase().onSuccess { lista -> _uiState.update { it.copy(especialidades = lista) } }
        }
    }

    fun onEspecialidadChange(id: String?) {
        _uiState.update { it.copy(especialidadId = id) }
        cargar()
    }

    fun onDesdeChange(fecha: String) {
        _uiState.update { it.copy(desde = fecha) }
        cargar()
    }

    fun onHastaChange(fecha: String) {
        _uiState.update { it.copy(hasta = fecha) }
        cargar()
    }

    fun limpiarFiltros() {
        _uiState.update { it.copy(especialidadId = null, desde = "", hasta = "") }
        cargar()
    }

    fun alternarIndicaciones(citaId: String) = _uiState.update {
        val expandidas = if (citaId in it.expandidas) it.expandidas - citaId else it.expandidas + citaId
        it.copy(expandidas = expandidas)
    }

    fun cargar() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getHistorialUseCase(s.especialidadId, s.desde.ifBlank { null }, s.hasta.ifBlank { null })
                .onSuccess { misCitas -> _uiState.update { it.copy(citas = misCitas.citas, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }
}
