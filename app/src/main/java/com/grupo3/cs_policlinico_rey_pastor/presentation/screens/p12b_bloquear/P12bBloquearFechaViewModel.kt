package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12b_bloquear

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.BloquearFechaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P12bBloquearFechaViewModel @Inject constructor(
    private val bloquearFechaUseCase: BloquearFechaUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(P12bBloquearFechaUiState())
    val uiState = _uiState.asStateFlow()

    fun onFechaChange(fecha: String) = _uiState.update { it.copy(fecha = fecha, error = null) }
    fun onMotivoChange(motivo: String) = _uiState.update { it.copy(motivo = motivo, error = null) }

    fun reiniciar() = _uiState.update { P12bBloquearFechaUiState() }

    fun confirmar(onExito: (Int) -> Unit) {
        val s = _uiState.value
        if (s.fecha.isBlank() || s.motivo.isBlank()) {
            _uiState.update { it.copy(error = "Elige la fecha y escribe el motivo") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            bloquearFechaUseCase(s.fecha, s.motivo.trim())
                .onSuccess { bloqueo ->
                    reiniciar()
                    onExito(bloqueo.citasAfectadas)
                }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.message) } }
        }
    }
}
