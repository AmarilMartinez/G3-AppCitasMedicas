package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p02_inicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonSuave
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipModalidad
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EstadoVacio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCompleta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeCampo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun P02InicioScreen(
    onElegirModalidad: (String) -> Unit,
    onVerMisCitas: () -> Unit,
    viewModel: P02InicioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    if (uiState.isLoading) {
        LoadingScreen()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = "Hola, ${uiState.nombre}", color = TextoOscuro, fontSize = 28.sp, fontWeight = FontWeight.Bold)

        val proxima = uiState.proxima
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Tu próxima cita",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro,
                modifier = Modifier.weight(1f)
            )
            if (proxima != null) ChipModalidad(proxima.modalidad)
        }

        if (proxima != null) {
            TarjetaProximaCita(cita = proxima, onVerMisCitas = onVerMisCitas)
        } else {
            TarjetaBlanca {
                EstadoVacio(
                    icono = Icons.Outlined.CalendarToday,
                    titulo = "No tienes citas programadas",
                    mensaje = "Agenda tu atención médica presencial o virtual fácilmente cuando lo necesites.",
                    textoBoton = "Reservar cita",
                    onBoton = { onElegirModalidad("PRESENCIAL") }
                )
            }
        }

        Column(modifier = Modifier.padding(top = 6.dp)) {
            Text(text = "Reservar cita", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(text = "¿Cómo quieres atenderte?", color = GrisTexto, fontSize = 14.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaModalidad(
                icono = Icons.Outlined.LocalHospital,
                titulo = "Presencial",
                modifier = Modifier.weight(1f),
                onClick = { onElegirModalidad("PRESENCIAL") }
            )
            TarjetaModalidad(
                icono = Icons.Outlined.Videocam,
                titulo = "Teleconsulta",
                modifier = Modifier.weight(1f),
                onClick = { onElegirModalidad("TELECONSULTA") }
            )
        }
    }
}

@Composable
private fun TarjetaProximaCita(cita: Cita, onVerMisCitas: () -> Unit) {
    TarjetaBlanca(borde = BordeCampo, espacio = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).background(FondoLavanda, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (cita.modalidad == "TELECONSULTA") Icons.Outlined.Videocam else Icons.Outlined.LocalHospital,
                    contentDescription = null,
                    tint = AzulPrimario
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = cita.especialidadNombre.uppercase(),
                    color = AzulBoton,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = cita.medicoNombre, color = TextoOscuro, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        Surface(color = FondoLavanda, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = "Fecha y hora", color = GrisTexto, fontSize = 12.sp)
                    Text(
                        text = textoFechaHora(cita),
                        color = AzulPrimario,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    cita.consultorio?.let { Text(text = it, color = GrisTexto, fontSize = 13.sp) }
                }
            }
        }
        BotonSuave(
            texto = "Ver mis citas",
            onClick = onVerMisCitas,
            icono = Icons.AutoMirrored.Outlined.EventNote,
            borde = BordeCampo
        )
    }
}

@Composable
private fun TarjetaModalidad(icono: ImageVector, titulo: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, FondoChip),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(AzulClaro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icono, contentDescription = null, tint = AzulPrimario)
            }
            Text(text = titulo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextoOscuro)
        }
    }
}

private fun textoFechaHora(cita: Cita): String {
    val fecha = formatearFechaCompleta(cita.fecha, conAnio = false).split(" ")
    val dia = fecha.getOrNull(0).orEmpty()
    val numero = fecha.getOrNull(1).orEmpty()
    val mes = fecha.getOrNull(3).orEmpty().take(3)
    val prefijo = if (cita.diasRestantes <= 0) "Hoy, " else ""
    return "$prefijo$dia $numero $mes • ${formatearHora(cita.hora)}"
}
