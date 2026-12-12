package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p08_avisos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Notificacion
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EstadoVacio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCorta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import java.time.LocalDate
import java.time.OffsetDateTime

@Composable
fun P08AvisosScreen(
    onReprogramar: (String, String, String) -> Unit,
    viewModel: P08AvisosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    if (uiState.isLoading) {
        LoadingScreen()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Avisos",
                    color = TextoOscuro,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = viewModel::marcarTodo, enabled = uiState.noLeidas > 0) {
                    Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Marcar todo como leído", fontWeight = FontWeight.SemiBold, color = AzulBoton)
                }
            }
        }

        if (uiState.avisos.isEmpty()) {
            item {
                EstadoVacio(
                    icono = Icons.Outlined.NotificationsNone,
                    titulo = "No tienes avisos",
                    mensaje = "Aquí verás la confirmación de tus citas y los cambios del médico"
                )
            }
        }

        items(uiState.avisos, key = { it.id }) { aviso ->
            TarjetaAviso(
                aviso = aviso,
                onClick = { viewModel.marcarLeido(aviso) },
                onReprogramar = { viewModel.reprogramar(aviso, onReprogramar) }
            )
        }
    }
}

@Composable
private fun TarjetaAviso(aviso: Notificacion, onClick: () -> Unit, onReprogramar: () -> Unit) {
    val afectada = aviso.tipo == "CITA_AFECTADA"
    val noLeido = !aviso.leido

    Surface(
        color = if (noLeido) FondoLavanda else Color.White,
        shape = RoundedCornerShape(16.dp),
        border = if (noLeido) null else BorderStroke(1.dp, BordeTarjeta),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            if (noLeido) {
                Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(AzulPrimario))
            }
            Column(
                modifier = Modifier.weight(1f).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    if (noLeido) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp, end = 10.dp)
                                .size(8.dp)
                                .background(AzulPrimario, CircleShape)
                        )
                    }
                    Text(
                        text = aviso.titulo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextoOscuro,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    when {
                        afectada && noLeido -> ChipEtiqueta(texto = "Importante", color = RojoError, fondo = RosaFondo)
                        noLeido -> ChipEtiqueta(texto = etiquetaFecha(aviso.fecha), color = AzulPrimario, fondo = AzulClaro)
                        else -> Text(text = etiquetaFecha(aviso.fecha), color = GrisTexto, fontSize = 13.sp)
                    }
                }
                Text(
                    text = aviso.mensaje,
                    color = GrisTexto,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(start = if (noLeido) 18.dp else 0.dp)
                )
                if (afectada && aviso.citaId != null) {
                    BotonPrincipal(texto = "Reprogramar", onClick = onReprogramar, icono = Icons.Outlined.EditCalendar)
                }
            }
        }
    }
}

private fun etiquetaFecha(fechaIso: String): String {
    val fecha = runCatching { OffsetDateTime.parse(fechaIso).toLocalDate() }.getOrNull() ?: return ""
    val hoy = LocalDate.now()
    return when (fecha) {
        hoy -> "Hoy"
        hoy.minusDays(1) -> "Ayer"
        else -> formatearFechaCorta(fecha.toString())
    }
}
