package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p13_perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.ActualizarPerfilUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.CerrarSesionUseCase
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.GetPerfilUseCase
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.ContadorAvisos
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P13PerfilViewModel @Inject constructor(
    private val getPerfilUseCase: GetPerfilUseCase,
    private val actualizarPerfilUseCase: ActualizarPerfilUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val contadorAvisos: ContadorAvisos,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(P13PerfilUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getPerfilUseCase()
                .onSuccess { perfil -> mostrarPerfil(perfil) }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(error.message.orEmpty()))
                }
        }
    }

    private fun mostrarPerfil(perfil: Perfil) {
        _uiState.update {
            it.copy(perfil = perfil, celular = perfil.celular, correo = perfil.correo, isLoading = false, guardando = false)
        }
    }

    fun onCelularChange(valor: String) = _uiState.update { it.copy(celular = valor.filter(Char::isDigit).take(9), errorCelular = null) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor.trim(), errorCorreo = null) }

    fun guardar() {
        val s = _uiState.value
        val errorCelular = if (s.celular.length != 9) "El celular debe tener 9 dígitos" else null
        val errorCorreo = if (!s.correo.contains("@")) "Ingresa un correo válido" else null
        if (errorCelular != null || errorCorreo != null) {
            _uiState.update { it.copy(errorCelular = errorCelular, errorCorreo = errorCorreo) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            actualizarPerfilUseCase(s.celular, s.correo)
                .onSuccess { perfil ->
                    mostrarPerfil(perfil)
                    eventBus.sendEvent(UiEvent.mostrarMensaje("Tus datos se guardaron"))
                }
                .onFailure { error ->
                    val mensaje = error.message
                    _uiState.update {
                        when ((error as? ErrorApi)?.codigo) {
                            "CELULAR_REGISTRADO" -> it.copy(errorCelular = mensaje)
                            "CORREO_REGISTRADO" -> it.copy(errorCorreo = mensaje)
                            else -> it
                        }.copy(guardando = false)
                    }
                    eventBus.sendEvent(UiEvent.mostrarMensaje(mensaje.orEmpty()))
                }
        }
    }

    fun pedirCerrarSesion(mostrar: Boolean) = _uiState.update { it.copy(confirmarSalida = mostrar) }

    fun cerrarSesion() {
        _uiState.update { it.copy(confirmarSalida = false) }
        contadorAvisos.actualizar(0)
        cerrarSesionUseCase()
    }
}
