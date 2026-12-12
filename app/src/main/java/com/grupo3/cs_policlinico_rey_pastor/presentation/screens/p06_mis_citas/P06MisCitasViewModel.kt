package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p06_mis_citas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.CancelarCitaUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetCitasPendientesUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P06MisCitasViewModel @Inject constructor(
    private val getCitasPendientesUseCase: GetCitasPendientesUseCase,
    private val cancelarCitaUseCase: CancelarCitaUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P06MisCitasUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.misCitas == null) }
            getCitasPendientesUseCase()
                .onSuccess { misCitas -> _uiState.update { it.copy(misCitas = misCitas, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }

    fun pedirCancelacion(cita: Cita) = _uiState.update { it.copy(citaACancelar = cita) }

    fun cerrarDialogos() = _uiState.update { it.copy(citaACancelar = null, telefonoFueraDePlazo = null) }

    fun confirmarCancelacion() {
        val cita = _uiState.value.citaACancelar ?: return
        cerrarDialogos()
        viewModelScope.launch {
            cancelarCitaUseCase(cita.id)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Tu cita fue cancelada"))
                    cargar()
                }
                .onFailure { error ->
                    val errorApi = error as? ErrorApi
                    if (errorApi?.codigo == "FUERA_DE_PLAZO") {
                        _uiState.update { it.copy(telefonoFueraDePlazo = errorApi.datos["telefono_policlinico"].orEmpty()) }
                    } else {
                        eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                    }
                    cargar()
                }
        }
    }
}
