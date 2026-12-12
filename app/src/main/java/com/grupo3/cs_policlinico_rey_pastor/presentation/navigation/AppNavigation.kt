package com.grupo3.cs_policlinico_rey_pastor.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01_login.P01LoginScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01b_registro.P01bRegistroScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p02_inicio.P02InicioScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p03_medicos.P03MedicosScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p04_horario.P04HorarioScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p05_confirmar.P05ConfirmarScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p06_mis_citas.P06MisCitasScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p07_historial.P07HistorialScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p08_avisos.P08AvisosScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p09_agenda.P09AgendaScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p10_ficha.P10FichaScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p11_atencion.P11AtencionScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12_horarios.P12HorariosScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p13_perfil.P13PerfilScreen

@Composable
fun AppNavigation(navController: NavHostController, rutaInicial: String) {
    val irAInicio: (String) -> Unit = { rol ->
        navController.navigate(RutasNav.rutaInicio(rol)) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }
    val irAReprogramar: (String, String, String) -> Unit = { medicoId, modalidad, citaId ->
        navController.navigate(RutasNav.p04Horario(medicoId, modalidad, citaId))
    }
    val irAMisCitas: () -> Unit = {
        navController.navigate(RutasNav.P06_MIS_CITAS) {
            popUpTo(RutasNav.P02_INICIO)
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = rutaInicial) {

        composable(RutasNav.P01_LOGIN) {
            P01LoginScreen(
                onLoginExitoso = irAInicio,
                onRegistrarse = { navController.navigate(RutasNav.P01B_REGISTRO) }
            )
        }

        composable(RutasNav.P01B_REGISTRO) {
            P01bRegistroScreen(
                onRegistrado = irAInicio,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(RutasNav.P02_INICIO) {
            P02InicioScreen(
                onElegirModalidad = { modalidad -> navController.navigate(RutasNav.p03Medicos(modalidad)) },
                onVerMisCitas = irAMisCitas
            )
        }

        composable(RutasNav.P03_MEDICOS) {
            P03MedicosScreen(
                onVerHorarios = { medicoId, modalidad -> navController.navigate(RutasNav.p04Horario(medicoId, modalidad)) }
            )
        }

        composable(
            route = RutasNav.P04_HORARIO,
            arguments = listOf(navArgument("citaId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) {
            P04HorarioScreen(
                onContinuar = { ruta -> navController.navigate(ruta) },
                onReprogramado = irAMisCitas
            )
        }

        composable(
            route = RutasNav.P05_CONFIRMAR,
            arguments = listOf("medicoNombre", "especialidad", "precio", "consultorio", "indicaciones").map { nombre ->
                navArgument(nombre) { type = NavType.StringType; nullable = true; defaultValue = null }
            }
        ) {
            P05ConfirmarScreen(
                onCambiarHorario = { navController.popBackStack() },
                onVerMisCitas = irAMisCitas,
                onReprogramarCita = irAReprogramar
            )
        }

        composable(RutasNav.P06_MIS_CITAS) {
            P06MisCitasScreen(
                onReprogramar = irAReprogramar,
                onReservar = {
                    navController.navigate(RutasNav.P02_INICIO) {
                        popUpTo(RutasNav.P02_INICIO) { inclusive = true }
                    }
                }
            )
        }

        composable(RutasNav.P07_HISTORIAL) {
            P07HistorialScreen()
        }

        composable(RutasNav.P08_AVISOS) {
            P08AvisosScreen(onReprogramar = irAReprogramar)
        }

        composable(RutasNav.P09_AGENDA) {
            P09AgendaScreen(
                onAbrirFicha = { pacienteId, citaId -> navController.navigate(RutasNav.p10Ficha(pacienteId, citaId)) },
                onAbrirPerfil = {
                    navController.navigate(RutasNav.P13_PERFIL) {
                        popUpTo(RutasNav.P09_AGENDA) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(RutasNav.P10_FICHA) {
            P10FichaScreen(
                onRegistrarAtencion = { pacienteId, citaId -> navController.navigate(RutasNav.p11Atencion(pacienteId, citaId)) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(RutasNav.P11_ATENCION) {
            P11AtencionScreen(
                onGuardado = { navController.popBackStack(RutasNav.P09_AGENDA, inclusive = false) },
                onCancelar = { navController.popBackStack() }
            )
        }

        composable(RutasNav.P12_HORARIOS) {
            P12HorariosScreen()
        }

        composable(RutasNav.P13_PERFIL) {
            P13PerfilScreen()
        }
    }
}
