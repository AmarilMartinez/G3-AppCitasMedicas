package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p11_atencion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.data.local.Cie10Local
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Atencion
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Diagnostico
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetFichaPacienteUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.RegistrarAtencionUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P11AtencionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFichaPacienteUseCase: GetFichaPacienteUseCase,
    private val registrarAtencionUseCase: RegistrarAtencionUseCase,
    private val cie10Local: Cie10Local,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val pacienteId: String = savedStateHandle["pacienteId"] ?: ""
    private val citaId: String = savedStateHandle["citaId"] ?: ""

    private val _uiState = MutableStateFlow(P11AtencionUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getFichaPacienteUseCase(pacienteId, citaId).onSuccess { ficha ->
                val p = ficha.paciente
                _uiState.update {
                    it.copy(
                        pacienteNombre = "${p.nombres} ${p.apellidos}",
                        pacienteDetalle = "${p.edad} años • DNI ${p.id} • HC N.° ${p.historiaClinicaNro}"
                    )
                }
            }
        }
    }

    fun onPresionChange(valor: String) = _uiState.update { it.copy(presion = valor.filter { c -> c.isDigit() || c == '/' }.take(7)) }
    fun onPulsoChange(valor: String) = _uiState.update { it.copy(pulso = valor.filter(Char::isDigit).take(3)) }
    fun onPesoChange(valor: String) = _uiState.update { it.copy(peso = valor.replace(',', '.').filter { c -> c.isDigit() || c == '.' }.take(5)) }
    fun onObservacionesChange(valor: String) = _uiState.update { it.copy(observaciones = valor) }
    fun onIndicacionesChange(valor: String) = _uiState.update { it.copy(indicaciones = valor) }

    fun onBusquedaChange(texto: String) {
        val elegidos = _uiState.value.diagnosticos.map { it.codigo }
        _uiState.update {
            it.copy(busqueda = texto, resultados = cie10Local.buscar(texto).filter { d -> d.codigo !in elegidos })
        }
    }

    fun agregarDiagnostico(diagnostico: Diagnostico) = _uiState.update {
        it.copy(diagnosticos = it.diagnosticos + diagnostico, busqueda = "", resultados = emptyList(), error = null)
    }

    fun quitarDiagnostico(diagnostico: Diagnostico) = _uiState.update {
        it.copy(diagnosticos = it.diagnosticos - diagnostico)
    }

    fun guardar(onExito: () -> Unit) {
        val s = _uiState.value
        if (s.diagnosticos.isEmpty()) {
            _uiState.update { it.copy(error = "Agrega al menos un diagnóstico CIE-10") }
            return
        }
        if (s.indicaciones.isBlank()) {
            _uiState.update { it.copy(error = "Escribe las indicaciones y la receta") }
            return
        }

        val atencion = Atencion(
            resultado = "ATENDIDA",
            presion = s.presion,
            pulso = s.pulso.toIntOrNull(),
            peso = s.peso.toDoubleOrNull(),
            diagnosticos = s.diagnosticos,
            observaciones = s.observaciones.trim(),
            indicacionesReceta = s.indicaciones.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }
            registrarAtencionUseCase(citaId, atencion)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Atención registrada y receta emitida"))
                    onExito()
                }
                .onFailure { error -> _uiState.update { it.copy(guardando = false, error = error.message) } }
        }
    }
}
