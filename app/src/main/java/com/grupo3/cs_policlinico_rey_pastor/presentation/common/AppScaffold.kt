package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEvent
import com.grupo3.cs_policlinico_rey_pastor.presentation.event.UiEventBus
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoApp
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppScaffold(
    navController: NavHostController,
    eventBus: UiEventBus,
    obtenerRol: () -> String?,
    noLeidas: Int,
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        eventBus.events.collectLatest { event ->
            when (event) {
                is UiEvent.mostrarMensaje -> snackbarHostState.showSnackbar(event.mensaje)
            }
        }
    }

    Scaffold(
        containerColor = FondoApp,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = { AppTopBar(navController, rutaActual, obtenerRol(), noLeidas) },
        bottomBar = { AppBottomBar(navController, rutaActual, obtenerRol(), noLeidas) }
    ) { paddingValues ->
        content(paddingValues)
    }
}
