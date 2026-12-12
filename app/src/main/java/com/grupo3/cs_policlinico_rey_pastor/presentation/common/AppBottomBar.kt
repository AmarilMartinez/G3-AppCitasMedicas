package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.grupo3.cs_policlinico_rey_pastor.presentation.navigation.BottomNavItem
import com.grupo3.cs_policlinico_rey_pastor.presentation.navigation.RutasNav
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError

@Composable
fun AppBottomBar(navController: NavHostController, rutaActual: String?, rol: String?, noLeidas: Int) {
    val opciones = if (rol == "MEDICO") {
        listOf(BottomNavItem.Agenda, BottomNavItem.Horarios, BottomNavItem.PerfilMedico)
    } else {
        listOf(BottomNavItem.Inicio, BottomNavItem.MisCitas, BottomNavItem.Historial, BottomNavItem.Avisos, BottomNavItem.Perfil)
    }

    if (opciones.none { it.ruta == rutaActual }) return

    NavigationBar(containerColor = Color.White) {
        opciones.forEach { item ->
            NavigationBarItem(
                icon = {
                    BadgedBox(badge = {
                        if (item == BottomNavItem.Avisos && noLeidas > 0) Badge(containerColor = RojoError)
                    }) {
                        Icon(item.icono, contentDescription = item.titulo)
                    }
                },
                label = { Text(item.titulo, fontWeight = if (rutaActual == item.ruta) FontWeight.Bold else FontWeight.Normal) },
                selected = rutaActual == item.ruta,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AzulBoton,
                    selectedTextColor = AzulBoton,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = GrisTexto,
                    unselectedTextColor = GrisTexto
                ),
                onClick = {
                    val inicio = RutasNav.rutaInicio(rol.orEmpty())
                    if (item.ruta == inicio) {
                        navController.popBackStack(inicio, inclusive = false)
                    } else navController.navigate(item.ruta) {
                        popUpTo(inicio) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
