package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01_login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.cs_policlinico_rey_pastor.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class P01LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(P01LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onUsuarioChange(valor: String) = _uiState.update { it.copy(usuario = valor, error = null) }
    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor, error = null) }

    fun ingresar(onExito: (String) -> Unit) {
        val state = _uiState.value
        if (state.usuario.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu usuario y tu contraseña") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            loginUseCase(state.usuario.trim(), state.password)
                .onSuccess { sesion ->
                    _uiState.update { it.copy(isLoading = false) }
                    onExito(sesion.rol)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }
}
