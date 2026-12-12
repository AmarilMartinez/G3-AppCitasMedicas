package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p06_mis_citas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonSuave
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipModalidad
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EstadoVacio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EtiquetaEstado
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.abrirEnlace
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCompleta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaLarga
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.llamarPoliclinico
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AmbarAfectada
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeAviso
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BotonAviso
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoAviso
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion

@Composable
fun P06MisCitasScreen(
    onReprogramar: (String, String, String) -> Unit,
    onReservar: () -> Unit,
    viewModel: P06MisCitasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    val misCitas = uiState.misCitas
    if (uiState.isLoading || misCitas == null) {
        LoadingScreen()
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Mis citas", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                Text(
                    text = buildAnnotatedString {
                        append("Paciente: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(misCitas.pacienteNombre) }
                    },
                    fontSize = 15.sp,
                    color = TextoOscuro
                )
                Text(
                    text = "Hoy es ${formatearFechaCompleta(misCitas.hoy)}",
                    color = AzulBoton,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (misCitas.citas.isEmpty()) {
            item {
                EstadoVacio(
                    icono = Icons.Outlined.EventAvailable,
                    titulo = "No tienes citas pendientes",
                    textoBoton = "Reservar cita",
                    onBoton = onReservar
                )
            }
        }

        items(misCitas.citas, key = { it.id }) { cita ->
            TarjetaCita(
                cita = cita,
                onUnirse = { cita.enlaceTeleconsulta?.let { abrirEnlace(context, it) } },
                onLlamar = { llamarPoliclinico(context, misCitas.telefonoPoliclinico) },
                onReprogramar = { onReprogramar(cita.medicoId, cita.modalidad, cita.id) },
                onCancelar = { viewModel.pedirCancelacion(cita) }
            )
        }

        item {
            Text(
                text = "Puedes reprogramar o cancelar hasta 12 horas antes",
                color = GrisTexto,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
        }
    }

    uiState.citaACancelar?.let { cita ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogos,
            title = { Text("¿Cancelar tu cita?") },
            text = {
                Text("Se cancelará tu cita de ${cita.especialidadNombre} del ${formatearFechaLarga(cita.fecha)} a las ${formatearHora(cita.hora)}.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmarCancelacion) { Text("Sí, cancelar", color = RojoError) }
            },
            dismissButton = { TextButton(onClick = viewModel::cerrarDialogos) { Text("No") } }
        )
    }

    uiState.telefonoFueraDePlazo?.let { telefono ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogos,
            title = { Text("Faltan menos de 12 horas") },
            text = { Text("Ya no puedes cambiar esta cita desde la app. Comunícate con el policlínico.") },
            confirmButton = {
                TextButton(onClick = {
                    llamarPoliclinico(context, telefono)
                    viewModel.cerrarDialogos()
                }) { Text("Llamar al policlínico") }
            },
            dismissButton = { TextButton(onClick = viewModel::cerrarDialogos) { Text("Cerrar") } }
        )
    }
}

@Composable
private fun TarjetaCita(
    cita: Cita,
    onUnirse: () -> Unit,
    onLlamar: () -> Unit,
    onReprogramar: () -> Unit,
    onCancelar: () -> Unit
) {
    val esHoy = cita.diasRestantes <= 0
    val esTeleconsulta = cita.modalidad == "TELECONSULTA"

    TarjetaBlanca(espacio = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ChipModalidad(cita.modalidad)
            if (!esTeleconsulta && cita.consultorio != null) {
                Text(
                    text = "• ${cita.consultorio}",
                    color = GrisTexto,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp).weight(1f)
                )
            }
            if (esTeleconsulta || cita.consultorio == null) Spacer(modifier = Modifier.weight(1f))
            when {
                cita.estado == "AFECTADA_BLOQUEO" -> EtiquetaEstado(cita.estado)
                esHoy -> ChipEtiqueta(texto = "HOY", color = RojoError, fondo = RosaFondo)
                cita.diasRestantes == 1 -> ChipEtiqueta(texto = "EN 1 DÍA", color = AzulPrimario, fondo = FondoChip)
                else -> ChipEtiqueta(texto = "EN ${cita.diasRestantes} DÍAS", color = AzulPrimario, fondo = FondoChip)
            }
        }
        HorizontalDivider(color = BordeTarjeta)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (esHoy) Icons.Outlined.Schedule else Icons.Outlined.Event,
                contentDescription = null,
                tint = AzulPrimario,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = textoCuando(cita),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AzulPrimario
            )
        }
        Text(text = cita.especialidadNombre, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextoOscuro)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = GrisTexto, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = cita.medicoNombre, color = TextoOscuro, fontSize = 15.sp)
        }

        if (esTeleconsulta && cita.estado == "CONFIRMADA") {
            BotonUnirse(cita = cita, onUnirse = onUnirse)
        }

        if (cita.puedeModificar) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSuave(
                    texto = "Reprogramar",
                    onClick = onReprogramar,
                    icono = Icons.Outlined.EditCalendar,
                    borde = BordeTarjeta,
                    modifier = Modifier.weight(1f)
                )
                BotonSuave(
                    texto = "Cancelar",
                    onClick = onCancelar,
                    icono = Icons.Outlined.Cancel,
                    colorTexto = RojoError,
                    borde = BordeTarjeta,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            AvisoDoceHoras(onLlamar = onLlamar)
        }
    }
}

@Composable
private fun BotonUnirse(cita: Cita, onUnirse: () -> Unit) {
    val habilitado = cita.puedeUnirse && cita.enlaceTeleconsulta != null
    Button(
        onClick = onUnirse,
        enabled = habilitado,
        colors = ButtonDefaults.buttonColors(containerColor = VerdeConfirmacion),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(60.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.VideoCall, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Unirme", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Text(
                text = when {
                    !habilitado -> "Se habilita 10 minutos antes"
                    cita.minutosParaInicio > 0 -> "Faltan ${cita.minutosParaInicio} minutos"
                    else -> "Tu consulta ya empezó"
                },
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun AvisoDoceHoras(onLlamar: () -> Unit) {
    Surface(
        color = FondoAviso,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BordeAviso),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = AmbarAfectada, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Faltan menos de 12 horas. Para reprogramar o cancelar comunícate con el policlínico.",
                    fontSize = 14.sp,
                    color = TextoOscuro
                )
            }
            BotonSuave(
                texto = "Llamar al policlínico",
                onClick = onLlamar,
                icono = Icons.Outlined.Call,
                colorTexto = TextoOscuro,
                fondo = BotonAviso,
                borde = BordeAviso
            )
        }
    }
}

private fun textoCuando(cita: Cita): String {
    if (cita.diasRestantes <= 0) return "Hoy ${formatearHora(cita.hora)}"
    val partes = formatearFechaCompleta(cita.fecha, conAnio = false).split(" ")
    val dia = partes.getOrNull(0).orEmpty().replaceFirstChar { it.uppercase() }
    val numero = partes.getOrNull(1).orEmpty()
    val mes = partes.getOrNull(3).orEmpty().take(3)
    return "$dia $numero $mes, ${formatearHora(cita.hora)}"
}
