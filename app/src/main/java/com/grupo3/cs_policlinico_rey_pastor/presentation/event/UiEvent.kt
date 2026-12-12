package com.grupo3.cs_policlinico_rey_pastor.presentation.event

interface UiEvent {
    data class mostrarMensaje(val mensaje: String) : UiEvent
}
