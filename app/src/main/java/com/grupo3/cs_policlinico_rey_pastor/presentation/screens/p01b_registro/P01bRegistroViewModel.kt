package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01b_registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ErrorApi
import com.grupo3.cs_policlinico_rey_pastor.domain.model.NuevoPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.RegistrarPacienteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P01bRegistroViewModel @Inject constructor(
    private val registrarPacienteUseCase: RegistrarPacienteUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(P01bRegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun onDniChange(valor: String) = _uiState.update { it.copy(dni = valor.filter(Char::isDigit).take(8), errorDni = null, dniRegistrado = false) }
    fun onNombresChange(valor: String) = _uiState.update { it.copy(nombres = valor) }
    fun onApellidosChange(valor: String) = _uiState.update { it.copy(apellidos = valor) }
    fun onFechaNacimientoChange(valor: String) = _uiState.update { it.copy(fechaNacimiento = valor) }
    fun onCelularChange(valor: String) = _uiState.update { it.copy(celular = valor.filter(Char::isDigit).take(9), errorCelular = null) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor.trim(), errorCorreo = null) }
    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor, errorPassword = null) }
    fun onConsentimientoChange(valor: Boolean) = _uiState.update { it.copy(consentimiento = valor) }

    fun registrar(onExito: (String) -> Unit) {
        val s = _uiState.value
        val errorDni = if (s.dni.length != 8) "El DNI debe tener 8 dígitos" else null
        val errorCelular = if (s.celular.length != 9) "El celular debe tener 9 dígitos" else null
        val errorCorreo = if (!s.correo.contains("@")) "Ingresa un correo válido" else null
        val errorPassword = if (s.password.length < 8) "La contraseña debe tener al menos 8 caracteres" else null
        val faltanDatos = s.nombres.isBlank() || s.apellidos.isBlank() || s.fechaNacimiento.isBlank()

        _uiState.update {
            it.copy(
                errorDni = errorDni,
                errorCelular = errorCelular,
                errorCorreo = errorCorreo,
                errorPassword = errorPassword,
                errorGeneral = if (faltanDatos) "Completa todos los campos" else null
            )
        }
        if (errorDni != null || errorCelular != null || errorCorreo != null || errorPassword != null || faltanDatos) return

        val paciente = NuevoPaciente(
            dni = s.dni,
            nombres = s.nombres.trim(),
            apellidos = s.apellidos.trim(),
            fechaNacimiento = s.fechaNacimiento,
            celular = s.celular,
            correo = s.correo,
            password = s.password
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            registrarPacienteUseCase(paciente)
                .onSuccess { sesion ->
                    _uiState.update { it.copy(isLoading = false) }
                    onExito(sesion.rol)
                }
                .onFailure { error -> mostrarError(error) }
        }
    }

    private fun mostrarError(error: Throwable) {
        val mensaje = error.message
        _uiState.update {
            when ((error as? ErrorApi)?.codigo) {
                "DNI_REGISTRADO" -> it.copy(errorDni = "Este DNI ya tiene una cuenta", dniRegistrado = true)
                "CORREO_REGISTRADO" -> it.copy(errorCorreo = mensaje)
                "CELULAR_REGISTRADO" -> it.copy(errorCelular = mensaje)
                else -> it.copy(errorGeneral = mensaje)
            }.copy(isLoading = false)
        }
    }
}
