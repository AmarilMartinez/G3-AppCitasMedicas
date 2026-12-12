package com.grupo3.cs_policlinico_rey_pastor.data.remote.api

import com.grupo3.cs_policlinico_rey_pastor.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(private val sessionManager: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.obtenerSesion()?.token
        val peticion = if (token != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            chain.request()
        }

        val respuesta = chain.proceed(peticion)
        val sinPermiso = respuesta.code == 401 || respuesta.code == 403
        if (token != null && sinPermiso && !respuesta.peekBody(2048).string().contains("\"success\"")) {
            sessionManager.avisarSesionVencida()
        }
        return respuesta
    }
}
