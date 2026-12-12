package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12_horarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.AgregarTurnoUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.EliminarTurnoUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetHorariosUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P12HorariosViewModel @Inject constructor(
    private val getHorariosUseCase: GetHorariosUseCase,
    private val agregarTurnoUseCase: AgregarTurnoUseCase,
    private val eliminarTurnoUseCase: EliminarTurnoUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P12HorariosUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.horarios == null) }
            getHorariosUseCase()
                .onSuccess { horarios -> _uiState.update { it.copy(horarios = horarios, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }

    fun onDiaChange(dia: Int) = _uiState.update { it.copy(diaSemana = dia, errorFormulario = null) }
    fun onHoraInicioChange(hora: String) = _uiState.update { it.copy(horaInicio = hora, errorFormulario = null) }
    fun onHoraFinChange(hora: String) = _uiState.update { it.copy(horaFin = hora, errorFormulario = null) }
    fun onModalidadChange(modalidad: String) = _uiState.update { it.copy(modalidad = modalidad) }
    fun onDuracionChange(minutos: Int) = _uiState.update { it.copy(duracion = minutos) }

    fun guardarTurno() {
        val s = _uiState.value
        val cruce = s.horarios?.turnos.orEmpty().firstOrNull {
            it.diaSemana == s.diaSemana && s.horaInicio < it.horaFin && s.horaFin > it.horaInicio
        }
        val error = when {
            s.horaFin <= s.horaInicio -> "La hora de fin debe ser mayor que la hora de inicio"
            cruce != null -> "Este horario se cruza con el turno de ${formatearHora(cruce.horaInicio)} - ${formatearHora(cruce.horaFin)}"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorFormulario = error) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            agregarTurnoUseCase(s.diaSemana, s.horaInicio, s.horaFin, s.modalidad, s.duracion)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false, errorFormulario = null) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Horario agregado"))
                    cargar()
                }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, errorFormulario = e.message) } }
        }
    }

    fun pedirEliminar(turno: Turno?) = _uiState.update { it.copy(turnoAEliminar = turno) }

    fun eliminarTurno() {
        val turno = _uiState.value.turnoAEliminar ?: return
        pedirEliminar(null)
        viewModelScope.launch {
            eliminarTurnoUseCase(turno.id)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Horario eliminado"))
                    cargar()
                }
                .onFailure { error -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty())) }
        }
    }

    fun mostrarBloqueo(mostrar: Boolean) = _uiState.update { it.copy(mostrarBloqueo = mostrar) }

    fun onFechaBloqueada(citasAfectadas: Int) {
        mostrarBloqueo(false)
        viewModelScope.launch {
            eventBus.sendEvent(UiEvent.mostrarMensaje("Se afectaron $citasAfectadas citas"))
        }
        cargar()
    }
}
