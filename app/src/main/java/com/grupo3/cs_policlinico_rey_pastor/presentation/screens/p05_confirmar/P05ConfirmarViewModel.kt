package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p05_confirmar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetCitasPendientesUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.ReservarCitaUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P05ConfirmarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val reservarCitaUseCase: ReservarCitaUseCase,
    private val getCitasPendientesUseCase: GetCitasPendientesUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        P05ConfirmarUiState(
            medicoId = savedStateHandle["medicoId"] ?: "",
            medicoNombre = savedStateHandle["medicoNombre"] ?: "",
            especialidad = savedStateHandle["especialidad"] ?: "",
            modalidad = savedStateHandle["modalidad"] ?: "",
            fecha = savedStateHandle["fecha"] ?: "",
            hora = savedStateHandle["hora"] ?: "",
            precio = savedStateHandle.get<String>("precio")?.toDoubleOrNull() ?: 0.0,
            consultorio = savedStateHandle["consultorio"] ?: "",
            indicaciones = savedStateHandle["indicaciones"] ?: ""
        )
    )
    val uiState = _uiState.asStateFlow()

    fun onMotivoChange(valor: String) = _uiState.update { it.copy(motivo = valor.take(200)) }

    fun cerrarDialogoDuplicada() = _uiState.update { it.copy(citaDuplicadaId = null) }

    fun confirmar(onVolverAHorarios: () -> Unit) {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            reservarCitaUseCase(s.medicoId, s.modalidad, s.fecha, s.hora, s.motivo)
                .onSuccess { cita -> _uiState.update { it.copy(isLoading = false, citaReservada = cita) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    val errorApi = error as? ErrorApi
                    when (errorApi?.codigo) {
                        "CITA_DUPLICADA" -> _uiState.update { it.copy(citaDuplicadaId = errorApi.datos["cita_id"]) }
                        "HORARIO_TOMADO", "HORARIO_NO_DISPONIBLE", "FECHA_BLOQUEADA" -> {
                            eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                            onVolverAHorarios()
                        }
                        else -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                    }
                }
        }
    }

    fun reprogramarDuplicada(onAbrir: (String, String, String) -> Unit) {
        val citaId = _uiState.value.citaDuplicadaId ?: return
        cerrarDialogoDuplicada()
        viewModelScope.launch {
            getCitasPendientesUseCase()
                .onSuccess { misCitas ->
                    val cita = misCitas.citas.firstOrNull { it.id == citaId }
                    if (cita != null) {
                        onAbrir(cita.medicoId, cita.modalidad, cita.id)
                    } else {
                        eventBus.sendEvent(UiEvent.mostrarMensaje("No encontramos esa cita"))
                    }
                }
                .onFailure { error -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty())) }
        }
    }
}
