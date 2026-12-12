package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.grupo3.cs_policlinico_rey_pastor.presentation.navigation.RutasNav
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun AppTopBar(navController: NavHostController, rutaActual: String?, rol: String?, noLeidas: Int) {
    if (rutaActual == null || rutaActual == RutasNav.P01_LOGIN || rutaActual == RutasNav.P01B_REGISTRO || rutaActual == RutasNav.P09_AGENDA) return

    val esPrincipal = rutaActual in RutasNav.rutasPrincipales
    val esPaciente = rol != "MEDICO"

    Row(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (esPrincipal) {
            Spacer(modifier = Modifier.width(4.dp))
            LogoCitaSmart()
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (rutaActual == RutasNav.P13_PERFIL) {
                    Text(text = "Mi perfil", color = TextoOscuro, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(text = "POLICLÍNICO REY PASTOR", color = AzulBoton, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text(text = "CitaSmart", color = AzulBoton, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Policlínico Rey Pastor", color = GrisTexto, fontSize = 12.sp)
                }
            }
        } else {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextoOscuro)
            }
            Text(
                text = RutasNav.getTitulo(rutaActual),
                color = TextoOscuro,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        if (esPaciente && esPrincipal && rutaActual != RutasNav.P13_PERFIL) {
            IconButton(onClick = { irA(navController, RutasNav.P08_AVISOS, rol) }) {
                BadgedBox(badge = { if (noLeidas > 0) Badge(containerColor = RojoError) }) {
                    Icon(Icons.Outlined.NotificationsNone, contentDescription = "Avisos", tint = TextoOscuro)
                }
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(FondoChip, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = { irA(navController, RutasNav.P13_PERFIL, rol) }) {
                Icon(Icons.Outlined.PersonOutline, contentDescription = "Mi perfil", tint = AzulPrimario)
            }
        }
    }
}

@Composable
fun LogoCitaSmart(tamano: Int = 36) {
    Box(
        modifier = Modifier
            .size(tamano.dp)
            .background(AzulPrimario, RoundedCornerShape((tamano / 4).dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size((tamano * 0.55f).dp)
                .background(Color.White, RoundedCornerShape((tamano / 10).dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size((tamano * 0.5f).dp))
        }
    }
}

private fun irA(navController: NavHostController, ruta: String, rol: String?) {
    navController.navigate(ruta) {
        popUpTo(RutasNav.rutaInicio(rol.orEmpty())) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
