package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p03_medicos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Medico
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.AvatarIniciales
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EstadoVacio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.textoModalidad
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeOscuro

@Composable
fun P03MedicosScreen(
    onVerHorarios: (String, String) -> Unit,
    viewModel: P03MedicosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val especialidad = uiState.especialidades.firstOrNull { it.id == uiState.especialidadId }?.nombre

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = FondoLavanda,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BordeTarjeta),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Apartment, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("Modalidad: ")
                            withStyle(SpanStyle(color = AzulBoton)) { append(textoModalidad(uiState.modalidad)) }
                        },
                        color = TextoOscuro,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::cambiarModalidad) {
                        Text("Cambiar", color = AzulPrimario, fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                placeholder = { Text("Buscar médico o especialidad", color = GrisTexto) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GrisTexto) },
                trailingIcon = {
                    if (uiState.busqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onBusquedaChange("") }) {
                            Icon(Icons.Outlined.Cancel, contentDescription = "Limpiar", tint = GrisTexto)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = FondoLavanda,
                    focusedContainerColor = FondoLavanda,
                    unfocusedBorderColor = BordeTarjeta,
                    focusedBorderColor = AzulBoton
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChipEspecialidad("Todas", uiState.especialidadId == null) { viewModel.seleccionarEspecialidad(null) }
            uiState.especialidades.forEach { esp ->
                ChipEspecialidad(esp.nombre, uiState.especialidadId == esp.id) { viewModel.seleccionarEspecialidad(esp.id) }
            }
        }

        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Médicos en ${especialidad ?: "todas las especialidades"}",
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = TextoOscuro,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${uiState.total} ${if (uiState.total == 1) "especialista" else "especialistas"}",
                color = GrisTexto,
                fontSize = 13.sp
            )
        }

        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = AzulPrimario)
        }

        if (!uiState.isLoading && uiState.medicos.isEmpty()) {
            EstadoVacio(
                icono = Icons.Outlined.PersonSearch,
                titulo = "No encontramos resultados",
                mensaje = if (uiState.busqueda.isNotBlank()) "No hay especialistas disponibles para \"${uiState.busqueda}\". Intenta con otra especialidad o revisa la ortografía." else "Intenta con otra especialidad o modalidad."
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(uiState.medicos, key = { it.id }) { medico ->
                TarjetaMedico(medico = medico, onVerHorarios = { onVerHorarios(medico.id, uiState.modalidad) })
            }
        }
    }
}

@Composable
private fun ChipEspecialidad(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (seleccionado) AzulPrimario else Color.White,
        border = if (seleccionado) null else BorderStroke(1.dp, BordeTarjeta)
    ) {
        Text(
            text = texto,
            color = if (seleccionado) Color.White else TextoOscuro,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun TarjetaMedico(medico: Medico, onVerHorarios: () -> Unit) {
    val disponible = medico.conCupos
    val colorTexto = if (disponible) TextoOscuro else GrisTexto.copy(alpha = 0.7f)

    TarjetaBlanca(fondo = if (disponible) Color.White else FondoLavanda, espacio = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarIniciales(
                nombre = medico.nombresCompletos,
                tamano = 68.dp,
                forma = RoundedCornerShape(14.dp),
                fondo = if (disponible) Color(0xFFDDE7F5) else BordeTarjeta,
                colorTexto = if (disponible) AzulPrimario else GrisTexto
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (disponible) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(50), color = VerdeClaro) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(6.dp).background(VerdeOscuro, CircleShape))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(text = "Disponible", color = VerdeOscuro, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    ChipEtiqueta(texto = "Sin cupos disponibles", color = RojoError.copy(alpha = 0.75f), fondo = RosaFondo)
                }
                Text(
                    text = medico.nombresCompletos,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = colorTexto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = medico.especialidadNombre,
                    color = if (disponible) AzulBoton else colorTexto,
                    fontSize = 15.sp
                )
            }
        }
        Surface(color = if (disponible) FondoLavanda else BordeTarjeta.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(text = "Días de atención:", color = colorTexto, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(
                    text = medico.diasAtencionResumen.replace(" - ", " · ").replace(",", " ·"),
                    color = colorTexto,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
        if (disponible) {
            BotonPrincipal(
                texto = "Ver horarios",
                iconoFinal = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = onVerHorarios,
                color = AzulBoton
            )
        }
    }
}
