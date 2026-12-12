package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12_horarios

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.MoreTime
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Bloqueo
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Turno
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipModalidad
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.SelectorOpciones
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCompleta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12b_bloquear.P12bBloquearFechaSheet
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaBorde
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

private val dias = listOf(
    1 to "Lunes", 2 to "Martes", 3 to "Miércoles", 4 to "Jueves", 5 to "Viernes", 6 to "Sábado", 7 to "Domingo"
)

private val horas = (6..22).flatMap { h -> listOf("%02d:00".format(h), "%02d:30".format(h)) }
    .dropLast(1)
    .map { it to formatearHora(it) }

@Composable
fun P12HorariosScreen(viewModel: P12HorariosViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    val horarios = uiState.horarios
    if (uiState.isLoading || horarios == null) {
        LoadingScreen()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(text = "Mis horarios de atención", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(text = "Gestiona tus turnos de consulta y disponibilidad", fontSize = 14.sp, color = GrisTexto)
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = "Horarios registrados",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextoOscuro,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${horarios.turnos.size} ${if (horarios.turnos.size == 1) "turno activo" else "turnos activos"}",
                color = GrisTexto,
                fontSize = 12.sp
            )
        }
        if (horarios.turnos.isEmpty()) {
            Text(text = "Aún no tienes horarios registrados", color = GrisTexto)
        }
        horarios.turnos.sortedWith(compareBy({ it.diaSemana }, { it.horaInicio })).forEach { turno ->
            TarjetaTurno(turno = turno, onEliminar = { viewModel.pedirEliminar(turno) })
        }

        TarjetaBlanca(espacio = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.MoreTime, contentDescription = null, tint = TextoOscuro)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Agregar horario", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoOscuro)
            }
            HorizontalDivider(color = BordeTarjeta)
            Etiqueta("Día")
            SelectorOpciones(
                etiqueta = "",
                seleccionado = uiState.diaSemana,
                opciones = dias,
                onSeleccion = viewModel::onDiaChange,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Etiqueta("Hora inicio")
                    SelectorOpciones(
                        etiqueta = "",
                        seleccionado = uiState.horaInicio,
                        opciones = horas,
                        onSeleccion = viewModel::onHoraInicioChange
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Etiqueta("Hora fin")
                    SelectorOpciones(
                        etiqueta = "",
                        seleccionado = uiState.horaFin,
                        opciones = horas,
                        onSeleccion = viewModel::onHoraFinChange
                    )
                }
            }
            Etiqueta("Modalidad")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OpcionSegmento(
                    texto = "Presencial",
                    icono = Icons.Outlined.Apartment,
                    elegido = uiState.modalidad == "PRESENCIAL",
                    onClick = { viewModel.onModalidadChange("PRESENCIAL") },
                    modifier = Modifier.weight(1f)
                )
                OpcionSegmento(
                    texto = "Teleconsulta",
                    icono = Icons.Outlined.Videocam,
                    elegido = uiState.modalidad == "TELECONSULTA",
                    onClick = { viewModel.onModalidadChange("TELECONSULTA") },
                    modifier = Modifier.weight(1f)
                )
            }
            Etiqueta("Duración de cita")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(20, 30, 45).forEach { minutos ->
                    val elegido = uiState.duracion == minutos
                    OpcionSegmento(
                        texto = "$minutos min",
                        icono = if (elegido) Icons.Filled.Check else null,
                        elegido = elegido,
                        onClick = { viewModel.onDuracionChange(minutos) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            uiState.errorFormulario?.let { ErrorCruce(it) }
            BotonPrincipal(
                texto = "Guardar",
                onClick = viewModel::guardarTurno,
                cargando = uiState.guardando,
                icono = Icons.Outlined.Save
            )
        }

        Text(
            text = "Fechas bloqueadas",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextoOscuro,
            modifier = Modifier.padding(top = 4.dp)
        )
        if (horarios.bloqueos.isEmpty()) {
            Text(text = "No tienes fechas bloqueadas", color = GrisTexto)
        }
        horarios.bloqueos.sortedBy { it.fecha }.forEach { TarjetaBloqueo(it) }

        OutlinedButton(
            onClick = { viewModel.mostrarBloqueo(true) },
            border = BorderStroke(1.5.dp, AzulPrimario),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Outlined.EventBusy, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Bloquear una fecha", color = AzulPrimario, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    uiState.turnoAEliminar?.let { turno ->
        AlertDialog(
            onDismissRequest = { viewModel.pedirEliminar(null) },
            title = { Text("¿Eliminar este horario?") },
            text = {
                Text("${nombreDia(turno.diaSemana)} de ${formatearHora(turno.horaInicio)} a ${formatearHora(turno.horaFin)}. Solo se puede eliminar si no tiene citas futuras.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::eliminarTurno) { Text("Eliminar", color = RojoError) }
            },
            dismissButton = { TextButton(onClick = { viewModel.pedirEliminar(null) }) { Text("Cancelar") } }
        )
    }

    if (uiState.mostrarBloqueo) {
        P12bBloquearFechaSheet(
            onCerrar = { viewModel.mostrarBloqueo(false) },
            onBloqueada = viewModel::onFechaBloqueada
        )
    }
}

@Composable
private fun Etiqueta(texto: String) {
    Text(text = texto, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextoOscuro)
}

@Composable
private fun OpcionSegmento(
    texto: String,
    icono: ImageVector?,
    elegido: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Surface(
        onClick = onClick,
        color = if (elegido) AzulPrimario else FondoChip.copy(alpha = 0.6f),
        shape = RoundedCornerShape(10.dp),
        border = if (elegido) null else BorderStroke(1.dp, BordeTarjeta),
        modifier = modifier.height(46.dp)
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (icono != null) {
                Icon(icono, contentDescription = null, tint = if (elegido) Color.White else TextoOscuro, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = texto,
                color = if (elegido) Color.White else TextoOscuro,
                fontWeight = if (elegido) FontWeight.Bold else FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ErrorCruce(mensaje: String) {
    Surface(
        color = RosaFondo,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, RosaBorde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = RojoError, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = mensaje, color = RojoError, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun TarjetaTurno(turno: Turno, onEliminar: () -> Unit) {
    TarjetaBlanca(espacio = 6.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = nombreDia(turno.diaSemana), fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextoOscuro)
                    Spacer(modifier = Modifier.width(8.dp))
                    ChipModalidad(turno.modalidad)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (turno.modalidad == "TELECONSULTA") Icons.Outlined.Videocam else Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = GrisTexto,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${formatearHora(turno.horaInicio)} - ${formatearHora(turno.horaFin)} · citas de ${turno.duracionMinutos} min",
                        color = GrisTexto,
                        fontSize = 14.sp
                    )
                }
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Outlined.Delete, contentDescription = "Eliminar horario", tint = GrisTexto)
            }
        }
    }
}

@Composable
private fun TarjetaBloqueo(bloqueo: Bloqueo) {
    TarjetaBlanca(espacio = 4.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.EventBusy, contentDescription = null, tint = RojoError, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatearFechaCompleta(bloqueo.fecha).replaceFirstChar { it.uppercase() },
                fontWeight = FontWeight.Bold,
                color = TextoOscuro,
                modifier = Modifier.weight(1f)
            )
            ChipEtiqueta(
                texto = "${bloqueo.citasAfectadas} ${if (bloqueo.citasAfectadas == 1) "cita afectada" else "citas afectadas"}",
                color = RojoError,
                fondo = RosaFondo
            )
        }
        Text(text = bloqueo.motivo, color = GrisTexto, fontSize = 14.sp)
    }
}

private fun nombreDia(diaSemana: Int): String = dias.firstOrNull { it.first == diaSemana }?.second.orEmpty()
