package com.grupo3.cs_policlinico_rey_pastor.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val ruta: String, val titulo: String, val icono: ImageVector) {
    object Inicio : BottomNavItem(RutasNav.P02_INICIO, "Inicio", Icons.Outlined.Home)
    object MisCitas : BottomNavItem(RutasNav.P06_MIS_CITAS, "Mis citas", Icons.Outlined.CalendarMonth)
    object Historial : BottomNavItem(RutasNav.P07_HISTORIAL, "Historial", Icons.Outlined.History)
    object Avisos : BottomNavItem(RutasNav.P08_AVISOS, "Avisos", Icons.Outlined.Notifications)
    object Perfil : BottomNavItem(RutasNav.P13_PERFIL, "Perfil", Icons.Outlined.Person)
    object Agenda : BottomNavItem(RutasNav.P09_AGENDA, "Mi agenda", Icons.AutoMirrored.Outlined.EventNote)
    object Horarios : BottomNavItem(RutasNav.P12_HORARIOS, "Mis horarios", Icons.Outlined.Schedule)
    object PerfilMedico : BottomNavItem(RutasNav.P13_PERFIL, "Mi perfil", Icons.Outlined.Person)
}
