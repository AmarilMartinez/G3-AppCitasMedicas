package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p03_medicos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetEspecialidadesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetMedicosUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P03MedicosViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEspecialidadesUseCase: GetEspecialidadesUseCase,
    private val getMedicosUseCase: GetMedicosUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        P03MedicosUiState(modalidad = savedStateHandle.get<String>("modalidad") ?: "PRESENCIAL")
    )
    val uiState = _uiState.asStateFlow()

    private var busquedaJob: Job? = null

    init {
        cargarEspecialidades()
        buscarMedicos()
    }

    fun cambiarModalidad() {
        val nueva = if (_uiState.value.modalidad == "PRESENCIAL") "TELECONSULTA" else "PRESENCIAL"
        _uiState.update { it.copy(modalidad = nueva, especialidadId = null) }
        cargarEspecialidades()
        buscarMedicos()
    }

    fun seleccionarEspecialidad(id: String?) {
        _uiState.update { it.copy(especialidadId = id) }
        buscarMedicos()
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
        busquedaJob?.cancel()
        busquedaJob = viewModelScope.launch {
            delay(400)
            buscarMedicos()
        }
    }

    private fun cargarEspecialidades() {
        viewModelScope.launch {
            getEspecialidadesUseCase(_uiState.value.modalidad)
                .onSuccess { lista -> _uiState.update { it.copy(especialidades = lista) } }
                .onFailure { error -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty())) }
        }
    }

    private fun buscarMedicos() {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getMedicosUseCase(s.especialidadId, s.modalidad, s.busqueda)
                .onSuccess { resultado ->
                    _uiState.update { it.copy(medicos = resultado.medicos, total = resultado.total, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }
}
