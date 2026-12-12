package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p09_agenda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EstadoVacio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EtiquetaEstado
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.abrirEnlace
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCompleta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCorta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaLarga
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.textoModalidad
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeCampo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeOscuro

@Composable
fun P09AgendaScreen(
    onAbrirFicha: (String, String) -> Unit,
    onAbrirPerfil: () -> Unit,
    viewModel: P09AgendaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val agenda = uiState.agenda

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CabeceraMedico(
                    subtitulo = agenda?.let { "${it.medicoNombre} · ${it.especialidadNombre}" }.orEmpty(),
                    enTurno = agenda?.enTurno == true,
                    onAbrirPerfil = onAbrirPerfil
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SelectorVista(vista = uiState.vista, onCambiar = viewModel::cambiarVista)
                    Spacer(modifier = Modifier.weight(1f))
                    if (agenda != null) {
                        ChipEtiqueta(texto = nombreCorto(agenda.medicoNombre), color = AzulPrimario, fondo = AzulClaro)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tituloFecha(uiState.vista, uiState.fecha.toString(), agenda?.desde, agenda?.hasta),
                        autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = 24.sp),
                        maxLines = 1,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro,
                        modifier = Modifier.weight(1f).clickable(onClick = viewModel::irAHoy)
                    )
                    Text(text = uiState.fecha.year.toString(), color = GrisTexto, fontSize = 13.sp)
                    IconButton(onClick = { viewModel.moverFecha(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Anterior", tint = TextoOscuro)
                    }
                    IconButton(onClick = { viewModel.moverFecha(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Siguiente", tint = TextoOscuro)
                    }
                }
                HorizontalDivider(color = BordeTarjeta)
            }
        }

        uiState.aviso?.let { aviso ->
            item {
                Surface(
                    color = AzulClaro.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BordeCampo),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
                            Text(text = "AGENDA ACTUALIZADA", color = AzulPrimario, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = aviso.mensaje, color = TextoOscuro, fontSize = 13.sp)
                        }
                        IconButton(onClick = viewModel::cerrarAviso) {
                            Icon(Icons.Filled.Close, contentDescription = "Cerrar aviso", tint = GrisTexto)
                        }
                    }
                }
            }
        }

        if (uiState.isLoading) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = AzulPrimario) }
        }

        val citas = agenda?.citas.orEmpty().sortedWith(compareBy({ it.fecha }, { it.hora }))
        if (!uiState.isLoading && agenda != null && citas.isEmpty()) {
            item {
                EstadoVacio(
                    icono = Icons.Outlined.EventAvailable,
                    titulo = if (uiState.vista == "semana") "No tienes citas esta semana" else "No tienes citas este día"
                )
            }
        }

        items(citas, key = { it.id }) { cita ->
            TarjetaCitaMedico(
                cita = cita,
                mostrarFecha = uiState.vista == "semana",
                onClick = { onAbrirFicha(cita.pacienteId, cita.id) },
                onIniciarTeleconsulta = { cita.enlaceTeleconsulta?.let { abrirEnlace(context, it) } }
            )
        }
    }
}

@Composable
private fun CabeceraMedico(subtitulo: String, enTurno: Boolean, onAbrirPerfil: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "CitaSmart", color = AzulBoton, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitulo, color = GrisTexto, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (enTurno) {
            ChipEnTurno()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Surface(onClick = onAbrirPerfil, shape = CircleShape, color = AzulPrimario, modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Person, contentDescription = "Mi perfil", tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }
}

private fun nombreCorto(nombre: String): String {
    val partes = nombre.split(" ")
    return if (partes.size >= 3) "${partes[0]} ${partes[2]}" else nombre
}

@Composable
private fun ChipEnTurno() {
    Surface(shape = RoundedCornerShape(50), color = VerdeClaro) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).background(VerdeOscuro, CircleShape))
            Spacer(modifier = Modifier.width(5.dp))
            Text(text = "En turno", color = VerdeOscuro, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SelectorVista(vista: String, onCambiar: (String) -> Unit) {
    Surface(color = FondoChip, shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.padding(4.dp)) {
            listOf("dia" to "Día", "semana" to "Semana").forEach { (valor, texto) ->
                val elegido = vista == valor
                Surface(
                    onClick = { onCambiar(valor) },
                    color = if (elegido) Color.White else Color.Transparent,
                    shape = RoundedCornerShape(9.dp),
                    shadowElevation = if (elegido) 1.dp else 0.dp
                ) {
                    Text(
                        text = texto,
                        color = if (elegido) AzulPrimario else GrisTexto,
                        fontWeight = if (elegido) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaCitaMedico(
    cita: Cita,
    mostrarFecha: Boolean,
    onClick: () -> Unit,
    onIniciarTeleconsulta: () -> Unit
) {
    val esTeleconsulta = cita.modalidad == "TELECONSULTA"
    val puedeIniciar = esTeleconsulta && cita.puedeUnirse && cita.enlaceTeleconsulta != null
    val colorHora = if (esTeleconsulta) VerdeConfirmacion else AzulPrimario

    TarjetaBlanca(
        onClick = onClick,
        borde = if (puedeIniciar) VerdeConfirmacion else BordeTarjeta,
        grosorBorde = if (puedeIniciar) 1.5.dp else 1.dp,
        espacio = 4.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = formatearHora(cita.hora), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colorHora)
            Spacer(modifier = Modifier.width(8.dp))
            if (esTeleconsulta) {
                ChipEtiqueta(texto = textoModalidad(cita.modalidad), color = VerdeOscuro, fondo = VerdeClaro.copy(alpha = 0.6f))
            } else {
                ChipEtiqueta(texto = textoModalidad(cita.modalidad), color = GrisTexto, fondo = FondoChip)
            }
            Spacer(modifier = Modifier.weight(1f))
            EtiquetaEstado(cita.estado, paraMedico = true)
        }
        if (mostrarFecha) {
            Text(text = formatearFechaLarga(cita.fecha), color = AzulBoton, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(text = cita.pacienteNombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextoOscuro)
        Text(
            text = "${cita.pacienteEdad} años · ${cita.motivoConsulta.ifBlank { "Sin motivo registrado" }}",
            color = GrisTexto,
            fontSize = 13.sp
        )
        if (puedeIniciar) {
            Spacer(modifier = Modifier.width(4.dp))
            BotonPrincipal(
                texto = "Iniciar teleconsulta",
                onClick = onIniciarTeleconsulta,
                color = VerdeConfirmacion,
                icono = Icons.Outlined.VideoCall
            )
        }
    }
}

private fun tituloFecha(vista: String, fecha: String, desde: String?, hasta: String?): String {
    if (vista == "semana" && desde != null && hasta != null) {
        return "${formatearFechaCorta(desde).take(5)} – ${formatearFechaCorta(hasta)}"
    }
    return formatearFechaCompleta(fecha, conAnio = false).replaceFirstChar { it.uppercase() }
}
