package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p05_confirmar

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.coloresCampoBlanco
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formaCampo
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaCompleta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearHora
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearPrecio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.textoModalidad
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeOscuro

@Composable
fun P05ConfirmarScreen(
    onCambiarHorario: () -> Unit,
    onVerMisCitas: () -> Unit,
    onReprogramarCita: (String, String, String) -> Unit,
    viewModel: P05ConfirmarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cita = uiState.citaReservada

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(text = "Confirma tu cita", color = TextoOscuro, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(text = "Revisa los datos de tu atención médica antes de confirmar.", color = GrisTexto, fontSize = 15.sp)
        }

        TarjetaBlanca(espacio = 12.dp) {
            FilaDato(icono = Icons.Outlined.MedicalServices, titulo = "Especialidad y Médico") {
                Text(text = uiState.especialidad, color = VerdeConfirmacion, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(text = uiState.medicoNombre, color = TextoOscuro, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            }
            HorizontalDivider(color = BordeTarjeta)
            FilaDato(icono = Icons.Outlined.CalendarMonth, titulo = "Fecha y Hora") {
                Text(text = formatearFechaCompleta(uiState.fecha), color = AzulPrimario, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(text = formatearHora(uiState.hora), color = TextoOscuro, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            HorizontalDivider(color = BordeTarjeta)
            FilaDato(icono = Icons.Outlined.MeetingRoom, titulo = "Modalidad y Consultorio") {
                Text(
                    text = if (uiState.modalidad == "PRESENCIAL" && uiState.consultorio.isNotBlank()) {
                        "Presencial (${uiState.consultorio})"
                    } else {
                        textoModalidad(uiState.modalidad)
                    },
                    color = TextoOscuro,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
            HorizontalDivider(color = BordeTarjeta)
            FilaDato(
                icono = Icons.Outlined.Payments,
                titulo = "Precio referencial",
                fondoIcono = VerdeClaro,
                colorIcono = VerdeOscuro
            ) {
                Text(text = formatearPrecio(uiState.precio), color = AzulPrimario, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(text = "se paga en el policlínico", color = VerdeConfirmacion, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        if (cita == null) {
            OutlinedTextField(
                value = uiState.motivo,
                onValueChange = viewModel::onMotivoChange,
                label = { Text("Motivo de consulta (opcional)") },
                minLines = 2,
                shape = formaCampo,
                colors = coloresCampoBlanco(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.indicaciones.isNotBlank()) {
            Surface(color = FondoChip, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "Indicaciones previas", fontWeight = FontWeight.Bold, color = TextoOscuro, fontSize = 16.sp)
                        Text(text = uiState.indicaciones, color = TextoOscuro, fontSize = 15.sp)
                    }
                }
            }
        }

        if (cita == null) {
            BotonPrincipal(
                texto = "Confirmar cita",
                onClick = { viewModel.confirmar(onCambiarHorario) },
                cargando = uiState.isLoading,
                color = VerdeConfirmacion,
                icono = Icons.Outlined.CheckCircle
            )
            TextButton(onClick = onCambiarHorario, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AzulBoton, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cambiar horario", color = AzulBoton, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        } else {
            CitaReservada(cita = cita, onVerMisCitas = onVerMisCitas)
        }
    }

    if (uiState.citaDuplicadaId != null) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogoDuplicada,
            title = { Text("Ya tienes una cita pendiente de ${uiState.especialidad}") },
            text = { Text("Solo puedes tener una cita pendiente por especialidad. ¿Quieres reprogramar esa cita?") },
            confirmButton = {
                TextButton(onClick = { viewModel.reprogramarDuplicada(onReprogramarCita) }) {
                    Text("Reprogramar esa cita")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cerrarDialogoDuplicada) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun FilaDato(
    icono: ImageVector,
    titulo: String,
    fondoIcono: Color = FondoLavanda,
    colorIcono: Color = AzulPrimario,
    valores: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.size(36.dp).background(fondoIcono, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = titulo, color = GrisTexto, fontSize = 14.sp)
            valores()
        }
    }
}

@Composable
private fun CitaReservada(cita: Cita, onVerMisCitas: () -> Unit) {
    TarjetaBlanca(borde = VerdeConfirmacion.copy(alpha = 0.45f), grosorBorde = 1.5.dp, espacio = 12.dp) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(64.dp)
                .background(VerdeClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = VerdeOscuro, modifier = Modifier.size(34.dp))
        }
        Text(
            text = "¡Cita reservada!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextoOscuro,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Surface(color = FondoLavanda, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Código de cita: ${cita.id}",
                color = AzulPrimario,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
        }
        Text(
            text = "Ya aparece en Mis citas",
            color = GrisTexto,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        BotonPrincipal(texto = "Ver mis citas", onClick = onVerMisCitas, icono = Icons.Outlined.EventAvailable)
    }
}
