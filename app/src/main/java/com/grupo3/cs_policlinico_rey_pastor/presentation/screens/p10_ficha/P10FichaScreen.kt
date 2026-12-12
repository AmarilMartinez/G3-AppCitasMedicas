package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p10_ficha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.AtencionPrevia
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonSuave
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipModalidad
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EtiquetaEstado
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaLarga
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaMedia
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.NaranjaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.NaranjaNoAsistio
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import java.time.LocalDate

@Composable
fun P10FichaScreen(
    onRegistrarAtencion: (String, String) -> Unit,
    onVolver: () -> Unit,
    viewModel: P10FichaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar(onVolver)
    }

    val ficha = uiState.ficha
    if (uiState.isLoading || ficha == null) {
        LoadingScreen()
        return
    }
    val paciente = ficha.paciente
    val cita = ficha.cita

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TarjetaBlanca(espacio = 8.dp) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "${paciente.nombres} ${paciente.apellidos}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        color = TextoOscuro,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = "${paciente.edad} años", color = AzulBoton, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Text(
                    text = buildAnnotatedString {
                        append("DNI: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextoOscuro)) { append(paciente.id) }
                        append("   •   Celular: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextoOscuro)) { append(paciente.celular) }
                    },
                    color = GrisTexto,
                    fontSize = 14.sp
                )
                Text(
                    text = buildAnnotatedString {
                        append("Historia clínica: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextoOscuro)) { append("N.° ${paciente.historiaClinicaNro}") }
                    },
                    color = GrisTexto,
                    fontSize = 14.sp
                )
            }

            TarjetaMotivo(cita)

            ficha.atencion?.let { atencion ->
                TarjetaBlanca {
                    Text(text = "Atención registrada", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextoOscuro)
                    atencion.diagnosticos.forEach {
                        Text(text = "${it.codigo} · ${it.descripcion}", color = AzulPrimario, fontWeight = FontWeight.SemiBold)
                    }
                    Text(text = atencion.indicacionesReceta.ifBlank { "Sin indicaciones" }, color = TextoOscuro, fontSize = 14.sp)
                }
            }

            TarjetaBlanca(espacio = 12.dp) {
                Text(
                    text = "Atenciones anteriores en el policlínico",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextoOscuro
                )
                HorizontalDivider(color = BordeTarjeta)
                if (ficha.historial.isEmpty()) {
                    Text(text = "El paciente no tiene atenciones anteriores", color = GrisTexto, fontSize = 14.sp)
                }
                ficha.historial.forEach { AtencionAnterior(it) }
            }

            if (!cita.puedeAtender && cita.estado == "CONFIRMADA") {
                Text(text = "Podrás registrar la atención a la hora de la cita", color = GrisTexto, fontSize = 13.sp)
            }
        }

        if (cita.puedeAtender || cita.puedeMarcarNoAsistio) {
            Surface(color = Color.White, shadowElevation = 10.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (cita.puedeAtender) {
                        BotonPrincipal(
                            texto = "Registrar atención",
                            onClick = { onRegistrarAtencion(paciente.id, cita.id) },
                            color = AzulBoton,
                            icono = Icons.Outlined.EditNote
                        )
                    }
                    if (cita.puedeMarcarNoAsistio) {
                        BotonSuave(
                            texto = "No asistió",
                            onClick = { viewModel.pedirNoAsistio(true) },
                            icono = Icons.Outlined.PersonOff,
                            colorTexto = NaranjaNoAsistio,
                            fondo = NaranjaFondo
                        )
                    }
                }
            }
        }
    }

    if (uiState.confirmarNoAsistio) {
        AlertDialog(
            onDismissRequest = { viewModel.pedirNoAsistio(false) },
            title = { Text("¿El paciente no asistió?") },
            text = { Text("La cita quedará marcada como \"No asistió\".") },
            confirmButton = {
                TextButton(onClick = { viewModel.marcarNoAsistio(onVolver) }) { Text("Confirmar", color = NaranjaNoAsistio) }
            },
            dismissButton = { TextButton(onClick = { viewModel.pedirNoAsistio(false) }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaMotivo(cita: Cita) {
    TarjetaBlanca(espacio = 8.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "MOTIVO DE LA CITA",
                color = GrisTexto,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            ChipModalidad(cita.modalidad)
        }
        Text(
            text = cita.motivoConsulta.ifBlank { "Sin motivo registrado" },
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = TextoOscuro
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AzulBoton, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            val dia = if (cita.fecha == LocalDate.now().toString()) "Hoy" else formatearFechaLarga(cita.fecha)
            Text(text = "$dia, ${formatearHora(cita.hora)}", color = GrisTexto, fontSize = 14.sp, modifier = Modifier.weight(1f))
            EtiquetaEstado(cita.estado, paraMedico = true)
        }
    }
}

@Composable
private fun AtencionAnterior(previa: AtencionPrevia) {
    Surface(color = FondoLavanda, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${formatearFechaMedia(previa.fecha)} · ${previa.especialidadNombre} · ${previa.medicoNombre}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextoOscuro
                )
            }
            if (previa.diagnosticos.isNotEmpty()) {
                Text(text = "DIAGNÓSTICOS:", color = AzulPrimario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                previa.diagnosticos.forEach {
                    Text(text = "${it.codigo} · ${it.descripcion}", fontSize = 14.sp, color = TextoOscuro)
                }
            }
            Text(text = "INDICACIONES:", color = AzulPrimario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(text = previa.indicacionesReceta.ifBlank { "—" }, fontSize = 14.sp, color = TextoOscuro)
        }
    }
}
