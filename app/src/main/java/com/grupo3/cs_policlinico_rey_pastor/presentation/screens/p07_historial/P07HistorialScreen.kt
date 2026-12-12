package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p07_historial

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Cita
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFecha
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EstadoVacio
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EtiquetaEstado
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.SelectorOpciones
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formatearFechaMedia
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun P07HistorialScreen(viewModel: P07HistorialViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TarjetaBlanca(espacio = 6.dp) {
                Text(text = "Especialidad", fontSize = 15.sp, color = TextoOscuro)
                SelectorOpciones(
                    etiqueta = "",
                    seleccionado = uiState.especialidadId,
                    opciones = listOf<Pair<String?, String>>(null to "Todas") + uiState.especialidades.map { it.id to it.nombre },
                    onSeleccion = viewModel::onEspecialidadChange,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(text = "Rango de fechas", fontSize = 15.sp, color = TextoOscuro, modifier = Modifier.padding(top = 6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Desde", fontSize = 12.sp, color = TextoOscuro)
                        CampoFecha(etiqueta = "", fecha = uiState.desde, onFechaChange = viewModel::onDesdeChange)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Hasta", fontSize = 12.sp, color = TextoOscuro)
                        CampoFecha(etiqueta = "", fecha = uiState.hasta, onFechaChange = viewModel::onHastaChange)
                    }
                }
                if (uiState.especialidadId != null || uiState.desde.isNotBlank() || uiState.hasta.isNotBlank()) {
                    TextButton(onClick = viewModel::limpiarFiltros) { Text("Limpiar filtros", color = AzulBoton) }
                }
            }
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = AzulPrimario)
            }
        }

        if (!uiState.isLoading && uiState.citas.isEmpty()) {
            item {
                EstadoVacio(icono = Icons.Outlined.History, titulo = "No tienes citas en tu historial")
            }
        }

        items(uiState.citas, key = { it.id }) { cita ->
            TarjetaHistorial(
                cita = cita,
                expandida = cita.id in uiState.expandidas,
                onAlternar = { viewModel.alternarIndicaciones(cita.id) }
            )
        }
    }
}

@Composable
private fun TarjetaHistorial(cita: Cita, expandida: Boolean, onAlternar: () -> Unit) {
    TarjetaBlanca(
        borde = if (expandida) Color(0xFF8FA9BF) else BordeTarjeta,
        grosorBorde = if (expandida) 1.5.dp else 1.dp,
        espacio = 10.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EtiquetaEstado(cita.estado)
            Spacer(modifier = Modifier.weight(1f))
            Text(text = formatearFechaMedia(cita.fecha), fontWeight = FontWeight.Bold, color = TextoOscuro)
        }
        HorizontalDivider(color = BordeTarjeta)
        Column {
            Text(text = cita.especialidadNombre, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AzulPrimario)
            Text(text = cita.medicoNombre, fontSize = 16.sp, color = TextoOscuro)
        }

        if (cita.estado == "ATENDIDA") {
            Button(
                onClick = onAlternar,
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Ver indicaciones", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expandida) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (expandida) {
                Surface(
                    color = FondoLavanda,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BordeTarjeta),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Indicaciones del médico:", color = AzulPrimario, fontWeight = FontWeight.Bold)
                        }
                        Surface(color = Color.White, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = cita.indicaciones.ifBlank { "Sin indicaciones registradas" },
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = TextoOscuro,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        if (cita.diagnosticos.isNotEmpty()) {
                            Text(text = "Diagnósticos:", color = AzulPrimario, fontWeight = FontWeight.Bold)
                            cita.diagnosticos.forEach {
                                Text(text = "${it.codigo} · ${it.descripcion}", fontSize = 14.sp, color = GrisTexto)
                            }
                        }
                    }
                }
            }
        }
    }
}
