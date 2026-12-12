package com.grupo3.cs_policlinico_rey_pastor.data.local

import android.content.Context
import androidx.core.content.edit
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Sesion
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("sesion_citasmart", Context.MODE_PRIVATE)

    private val _sesionCerrada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesionCerrada = _sesionCerrada.asSharedFlow()

    fun guardarSesion(sesion: Sesion) {
        prefs.edit {
            putString("token", sesion.token)
            putString("rol", sesion.rol)
            putString("usuario_id", sesion.usuarioId)
            putString("nombre_mostrar", sesion.nombreMostrar)
        }
    }

    fun obtenerSesion(): Sesion? {
        val token = prefs.getString("token", null) ?: return null
        return Sesion(
            token = token,
            rol = prefs.getString("rol", "").orEmpty(),
            usuarioId = prefs.getString("usuario_id", "").orEmpty(),
            nombreMostrar = prefs.getString("nombre_mostrar", "").orEmpty()
        )
    }

    fun cerrarSesion() {
        prefs.edit { clear() }
        _sesionCerrada.tryEmit(Unit)
    }

    fun avisarSesionVencida() {
        if (obtenerSesion() != null) cerrarSesion()
    }
}
