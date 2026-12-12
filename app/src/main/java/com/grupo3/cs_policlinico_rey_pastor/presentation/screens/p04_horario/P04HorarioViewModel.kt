package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p04_horario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.model.HorarioLibre
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetDisponibilidadUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.ReprogramarCitaUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class P04HorarioViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDisponibilidadUseCase: GetDisponibilidadUseCase,
    private val reprogramarCitaUseCase: ReprogramarCitaUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val medicoId: String = savedStateHandle["medicoId"] ?: ""
    private val modalidad: String = savedStateHandle["modalidad"] ?: "PRESENCIAL"
    private val citaId: String? = savedStateHandle["citaId"]

    private val _uiState = MutableStateFlow(P04HorarioUiState(modoReprogramar = citaId != null))
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.disponibilidad == null) }
            getDisponibilidadUseCase(medicoId, modalidad)
                .onSuccess { disponibilidad ->
                    _uiState.update { estado ->
                        val diasLibres = disponibilidad.dias.filter { it.estado == "LIBRE" }
                        val fecha = estado.fechaSeleccionada?.takeIf { f -> diasLibres.any { it.fecha == f } }
                            ?: disponibilidad.proximaFechaDisponible
                        val horarios = diasLibres.firstOrNull { it.fecha == fecha }?.horarios.orEmpty()
                        estado.copy(
                            disponibilidad = disponibilidad,
                            fechaSeleccionada = fecha,
                            horarioSeleccionado = estado.horarioSeleccionado?.takeIf { it in horarios },
                            mes = fecha?.let { YearMonth.from(LocalDate.parse(it)) } ?: estado.mes,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }

    fun cambiarMes(meses: Long) = _uiState.update { it.copy(mes = it.mes.plusMonths(meses)) }

    fun seleccionarFecha(fecha: String) {
        _uiState.update { it.copy(fechaSeleccionada = fecha, horarioSeleccionado = null) }
    }

    fun seleccionarHorario(horario: HorarioLibre) = _uiState.update { it.copy(horarioSeleccionado = horario) }

    fun cerrarAvisoPlazo() = _uiState.update { it.copy(telefonoPoliclinico = null) }

    fun reprogramar(onExito: () -> Unit) {
        val s = _uiState.value
        val fecha = s.fechaSeleccionada ?: return
        val horario = s.horarioSeleccionado ?: return
        val id = citaId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            reprogramarCitaUseCase(id, fecha, horario.hora)
                .onSuccess {
                    _uiState.update { it.copy(enviando = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Tu cita fue reprogramada"))
                    onExito()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(enviando = false) }
                    val errorApi = error as? ErrorApi
                    when (errorApi?.codigo) {
                        "FUERA_DE_PLAZO" -> _uiState.update {
                            it.copy(telefonoPoliclinico = errorApi.datos["telefono_policlinico"].orEmpty())
                        }
                        "HORARIO_TOMADO", "HORARIO_NO_DISPONIBLE", "FECHA_BLOQUEADA" -> {
                            eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                            cargar()
                        }
                        else -> eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                    }
                }
        }
    }
}
