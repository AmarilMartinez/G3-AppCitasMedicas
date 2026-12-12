package com.grupo3.cs_policlinico_rey_pastor.presentation.event

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContadorAvisos @Inject constructor() {
    private val _noLeidas = MutableStateFlow(0)
    val noLeidas = _noLeidas.asStateFlow()

    fun actualizar(cantidad: Int) {
        _noLeidas.value = cantidad
    }
}
