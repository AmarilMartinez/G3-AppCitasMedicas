package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p04_horario

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.DiaDisponible
import com.grupo3.cs_policlinico_rey_pastor.domain.model.HorarioLibre
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.AvatarIniciales
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCompleta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaLarga
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.llamarPoliclinico
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.textoModalidad
import com.grupo3.cs_policlinico_rey_pastor.presentation.navigation.RutasNav
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisDeshabilitado
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import java.time.YearMonth

private val nombresMeses = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Setiembre", "Octubre", "Noviembre", "Diciembre"
)

@Composable
fun P04HorarioScreen(
    onContinuar: (String) -> Unit,
    onReprogramado: () -> Unit,
    viewModel: P04HorarioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    val disponibilidad = uiState.disponibilidad
    if (uiState.isLoading || disponibilidad == null) {
        LoadingScreen()
        return
    }

    val fechaElegida = uiState.fechaSeleccionada
    val diaElegido = disponibilidad.dias.firstOrNull { it.fecha == fechaElegida && it.estado == "LIBRE" }
    val horario = uiState.horarioSeleccionado

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarIniciales(
                    nombre = disponibilidad.medico.nombresCompletos,
                    tamano = 48.dp,
                    forma = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = disponibilidad.medico.nombresCompletos,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = TextoOscuro
                    )
                    Text(
                        text = "${disponibilidad.medico.especialidadNombre} • ${textoModalidad(disponibilidad.modalidad)}",
                        color = GrisTexto,
                        fontSize = 14.sp
                    )
                }
            }

            if (uiState.modoReprogramar) {
                Text(text = "Elige la nueva fecha y hora de tu cita", color = AzulBoton, fontWeight = FontWeight.SemiBold)
            }

            TarjetaBlanca(espacio = 10.dp) {
                Calendario(
                    mes = uiState.mes,
                    dias = disponibilidad.dias,
                    fechaSeleccionada = fechaElegida,
                    onCambiarMes = viewModel::cambiarMes,
                    onSeleccionar = viewModel::seleccionarFecha
                )
                disponibilidad.proximaFechaDisponible?.let {
                    Surface(color = FondoLavanda, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.EventAvailable, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Próxima fecha disponible: ${formatearFechaCompleta(it, conAnio = false)}",
                                color = TextoOscuro,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            if (diaElegido != null && fechaElegida != null) {
                TarjetaBlanca(espacio = 10.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = TextoOscuro)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Horarios libres",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextoOscuro,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = fechaCabecera(fechaElegida), color = GrisTexto, fontSize = 14.sp)
                    }
                    diaElegido.horarios.chunked(2).forEach { fila ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            fila.forEach { h ->
                                ChipHora(
                                    horario = h,
                                    seleccionado = h == horario,
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.seleccionarHorario(h) }
                                )
                            }
                            if (fila.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else if (disponibilidad.dias.none { it.estado == "LIBRE" }) {
                Text(text = "Este médico no tiene horarios libres en los próximos 30 días", color = GrisTexto)
            }
        }

        Surface(color = Color.White, shadowElevation = 10.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (fechaElegida != null && horario != null) {
                            "${fechaCabecera(fechaElegida)} ${fechaElegida.take(4)} • ${formatearHora(horario.hora)}"
                        } else {
                            "Elige una fecha y un horario"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextoOscuro
                    )
                }
                Button(
                    onClick = {
                        if (uiState.modoReprogramar) {
                            viewModel.reprogramar(onReprogramado)
                        } else if (horario != null) {
                            onContinuar(
                                RutasNav.p05Confirmar(
                                    medicoId = disponibilidad.medico.id,
                                    modalidad = disponibilidad.modalidad,
                                    fecha = fechaElegida.orEmpty(),
                                    hora = horario.hora,
                                    medicoNombre = disponibilidad.medico.nombresCompletos,
                                    especialidad = disponibilidad.medico.especialidadNombre,
                                    precio = disponibilidad.precioReferencial,
                                    consultorio = horario.consultorio,
                                    indicaciones = disponibilidad.indicacionesPrevias
                                )
                            )
                        }
                    },
                    enabled = horario != null && !uiState.enviando,
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (uiState.enviando) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    } else {
                        Text(
                            text = if (uiState.modoReprogramar) "Confirmar nuevo horario" else "Continuar",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    uiState.telefonoPoliclinico?.let { telefono ->
        AvisoFueraDePlazo(context, telefono, viewModel::cerrarAvisoPlazo)
    }
}

@Composable
private fun Calendario(
    mes: YearMonth,
    dias: List<DiaDisponible>,
    fechaSeleccionada: String?,
    onCambiarMes: (Long) -> Unit,
    onSeleccionar: (String) -> Unit
) {
    val estados = dias.associate { it.fecha to it.estado }
    val espaciosIniciales = mes.atDay(1).dayOfWeek.value % 7
    val celdas: List<Int?> = List(espaciosIniciales) { null } + (1..mes.lengthOfMonth()).toList()

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "${nombresMeses[mes.monthValue - 1]} ${mes.year}",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = TextoOscuro,
            modifier = Modifier.weight(1f)
        )
        BotonMes(onClick = { onCambiarMes(-1) }, siguiente = false)
        Spacer(modifier = Modifier.width(8.dp))
        BotonMes(onClick = { onCambiarMes(1) }, siguiente = true)
    }

    Row {
        listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb").forEach {
            Text(
                text = it,
                color = GrisTexto,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }

    celdas.chunked(7).forEach { semana ->
        Row {
            semana.forEach { dia ->
                Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                    if (dia != null) {
                        val fecha = mes.atDay(dia).toString()
                        DiaCalendario(
                            dia = dia,
                            estado = estados[fecha],
                            seleccionado = fecha == fechaSeleccionada,
                            onClick = { onSeleccionar(fecha) }
                        )
                    }
                }
            }
            repeat(7 - semana.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun BotonMes(onClick: () -> Unit, siguiente: Boolean) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(containerColor = FondoChip),
        modifier = Modifier.size(40.dp)
    ) {
        Icon(
            imageVector = if (siguiente) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = if (siguiente) "Mes siguiente" else "Mes anterior",
            tint = TextoOscuro
        )
    }
}

@Composable
private fun DiaCalendario(dia: Int, estado: String?, seleccionado: Boolean, onClick: () -> Unit) {
    val libre = estado == "LIBRE"
    val sinCupo = estado == "SIN_CUPO"
    val fondo = when {
        seleccionado -> AzulPrimario
        libre -> FondoChip
        sinCupo -> FondoLavanda
        else -> Color.Transparent
    }
    val colorNumero = when {
        seleccionado -> Color.White
        libre -> AzulPrimario
        sinCupo -> GrisTexto
        else -> GrisDeshabilitado
    }
    val subtitulo = when {
        seleccionado -> "Elegido"
        libre -> "Libre"
        sinCupo -> "Sin cupo"
        else -> null
    }
    val colorSubtitulo = when {
        seleccionado -> Color.White
        sinCupo -> RojoError
        else -> AzulBoton
    }
    val modificador = Modifier.fillMaxSize().background(fondo, RoundedCornerShape(10.dp))
    Column(
        modifier = if (libre) modificador.clickable(onClick = onClick) else modificador,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dia.toString(),
            color = colorNumero,
            fontSize = 16.sp,
            fontWeight = if (libre || seleccionado) FontWeight.Bold else FontWeight.Normal,
            textDecoration = if (sinCupo) TextDecoration.LineThrough else null
        )
        subtitulo?.let {
            Text(text = it, color = colorSubtitulo, fontSize = 9.sp, lineHeight = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ChipHora(horario: HorarioLibre, seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (seleccionado) AzulPrimario else FondoLavanda,
        modifier = modifier.height(56.dp).clickable(onClick = onClick)
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (seleccionado) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = formatearHora(horario.hora),
                color = if (seleccionado) Color.White else TextoOscuro,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
private fun AvisoFueraDePlazo(context: Context, telefono: String, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Faltan menos de 12 horas") },
        text = { Text("Ya no puedes cambiar esta cita desde la app. Comunícate con el policlínico.") },
        confirmButton = {
            TextButton(onClick = {
                llamarPoliclinico(context, telefono)
                onCerrar()
            }) { Text("Llamar al policlínico") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}

private fun fechaCabecera(fecha: String): String {
    val partes = formatearFechaLarga(fecha).split(" ")
    if (partes.size < 3) return fecha
    return "${partes[0].replaceFirstChar { it.uppercase() }} ${partes[1]} ${partes[2].replaceFirstChar { it.uppercase() }}"
}
