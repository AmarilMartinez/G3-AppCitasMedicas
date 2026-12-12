package com.grupo3.cs_policlinico_rey_pastor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.grupo3.cs_policlinico_rey_pastor.data.local.SessionManager
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.AppScaffold
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.ContadorAvisos
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import com.grupo3.cs_policlinico_rey_pastor.presentation.navigation.AppNavigation
import com.grupo3.cs_policlinico_rey_pastor.presentation.navigation.RutasNav
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.CitaSmartTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var eventBus: UiEventBus

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var contadorAvisos: ContadorAvisos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val rutaInicial = sessionManager.obtenerSesion()?.let { RutasNav.rutaInicio(it.rol) } ?: RutasNav.P01_LOGIN

        setContent {
            CitaSmartTheme {
                val navController = rememberNavController()
                val noLeidas by contadorAvisos.noLeidas.collectAsState()

                LaunchedEffect(Unit) {
                    sessionManager.sesionCerrada.collect {
                        contadorAvisos.actualizar(0)
                        navController.navigate(RutasNav.P01_LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }

                AppScaffold(
                    navController = navController,
                    eventBus = eventBus,
                    obtenerRol = { sessionManager.obtenerSesion()?.rol },
                    noLeidas = noLeidas
                ) { paddingValues ->
                    Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                        AppNavigation(navController = navController, rutaInicial = rutaInicial)
                    }
                }
            }
        }
    }
}
