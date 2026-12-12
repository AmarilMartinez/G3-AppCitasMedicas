package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01c_recuperar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.RestablecerPasswordUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.SolicitarCodigoUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P01cRecuperarViewModel @Inject constructor(
    private val solicitarCodigoUseCase: SolicitarCodigoUseCase,
    private val restablecerPasswordUseCase: RestablecerPasswordUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P01cRecuperarUiState())
    val uiState = _uiState.asStateFlow()

    fun onUsuarioChange(valor: String) = _uiState.update { it.copy(usuario = valor.trim(), error = null) }
    fun onCodigoChange(valor: String) = _uiState.update { it.copy(codigo = valor.filter(Char::isDigit).take(6), error = null) }
    fun onNuevaPasswordChange(valor: String) = _uiState.update { it.copy(nuevaPassword = valor, error = null) }

    fun reiniciar() = _uiState.update { P01cRecuperarUiState() }

    fun enviarCodigo() {
        val usuario = _uiState.value.usuario
        if (usuario.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu correo o celular") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            solicitarCodigoUseCase(usuario)
                .onSuccess { respuesta ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            codigoEnviado = true,
                            mensaje = respuesta.mensaje,
                            codigoDemo = respuesta.codigoDemo
                        )
                    }
                }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.message) } }
        }
    }

    fun guardarPassword(onExito: () -> Unit) {
        val s = _uiState.value
        when {
            s.codigo.length != 6 -> _uiState.update { it.copy(error = "El código tiene 6 dígitos") }
            s.nuevaPassword.length < 8 -> _uiState.update { it.copy(error = "La contraseña debe tener al menos 8 caracteres") }
            else -> viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                restablecerPasswordUseCase(s.usuario, s.codigo, s.nuevaPassword)
                    .onSuccess { mensaje ->
                        _uiState.update { it.copy(isLoading = false) }
                        eventBus.sendEvent(UiEvent.mostrarMensaje(mensaje.ifBlank { "Tu contraseña fue actualizada" }))
                        onExito()
                    }
                    .onFailure { error ->
                        val texto = if ((error as? ErrorApi)?.codigo == "OTP_INVALIDO") {
                            "El código es incorrecto o ya venció"
                        } else {
                            error.message
                        }
                        _uiState.update { it.copy(isLoading = false, error = texto) }
                    }
            }
        }
    }
}
