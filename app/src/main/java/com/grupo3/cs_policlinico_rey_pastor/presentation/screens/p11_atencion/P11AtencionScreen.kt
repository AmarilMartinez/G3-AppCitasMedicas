package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p11_atencion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Diagnostico
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonSuave
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFormulario
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeOscuro

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun P11AtencionScreen(
    onGuardado: () -> Unit,
    onCancelar: () -> Unit,
    viewModel: P11AtencionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var mostrarBuscador by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            color = FondoLavanda,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BordeTarjeta),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "PACIENTE EN CONSULTA", color = AzulBoton, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = uiState.pacienteNombre, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoOscuro)
                    Text(text = uiState.pacienteDetalle, color = GrisTexto, fontSize = 13.sp)
                }
                ChipEtiqueta(texto = "En atención", color = VerdeOscuro, fondo = VerdeClaro)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Triaje y signos vitales", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextoOscuro)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CajaTriaje("Presión", uiState.presion, "120/80", KeyboardType.Number, viewModel::onPresionChange, Modifier.weight(1f))
                CajaTriaje("Pulso (lpm)", uiState.pulso, "72", KeyboardType.Number, viewModel::onPulsoChange, Modifier.weight(1f))
                CajaTriaje("Peso (kg)", uiState.peso, "64", KeyboardType.Decimal, viewModel::onPesoChange, Modifier.weight(1f))
            }
        }

        TarjetaBlanca(espacio = 10.dp) {
            Text(text = "Motivo de consulta y diagnóstico", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoOscuro)
            Text(text = "Selector rápido de diagnóstico:", color = TextoOscuro, fontSize = 13.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.diagnosticos.forEach { diagnostico ->
                    ChipDiagnostico(diagnostico = diagnostico, onQuitar = { viewModel.quitarDiagnostico(diagnostico) })
                }
            }
            Surface(
                color = FondoChip,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.clickable { mostrarBuscador = !mostrarBuscador }
            ) {
                Text(
                    text = "+ Cambiar o agregar CIE-10",
                    color = AzulPrimario,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            if (mostrarBuscador || uiState.diagnosticos.isEmpty()) {
                CampoFormulario(
                    etiqueta = "",
                    valor = uiState.busqueda,
                    onCambio = viewModel::onBusquedaChange,
                    placeholder = "Buscar por código o diagnóstico",
                    icono = Icons.Filled.Search
                )
                if (uiState.resultados.isNotEmpty()) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BordeTarjeta),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            uiState.resultados.forEachIndexed { indice, resultado ->
                                if (indice > 0) HorizontalDivider(color = BordeTarjeta)
                                Text(
                                    text = "${resultado.codigo} · ${resultado.descripcion}",
                                    fontSize = 14.sp,
                                    color = TextoOscuro,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.agregarDiagnostico(resultado) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
            CampoFormulario(
                etiqueta = "",
                valor = uiState.observaciones,
                onCambio = viewModel::onObservacionesChange,
                placeholder = "Observaciones de la consulta",
                lineas = 4
            )
        }

        TarjetaBlanca(espacio = 10.dp) {
            Text(text = "Indicaciones y receta", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextoOscuro)
            Text(
                text = "Detalla medicamentos, posología y recomendaciones de estilo de vida.",
                color = TextoOscuro,
                fontSize = 13.sp
            )
            CampoFormulario(
                etiqueta = "",
                valor = uiState.indicaciones,
                onCambio = viewModel::onIndicacionesChange,
                placeholder = "1. Medicamento - dosis - frecuencia",
                lineas = 5
            )
        }

        uiState.error?.let { Text(text = it, color = RojoError, fontSize = 14.sp) }

        BotonPrincipal(
            texto = "Guardar y emitir receta",
            onClick = { viewModel.guardar(onGuardado) },
            cargando = uiState.guardando,
            color = VerdeConfirmacion,
            icono = Icons.Outlined.CheckCircle
        )
        BotonSuave(texto = "Cancelar", onClick = onCancelar, colorTexto = TextoOscuro)
        Spacer(modifier = Modifier.size(8.dp))
    }
}

@Composable
private fun CajaTriaje(
    titulo: String,
    valor: String,
    ejemplo: String,
    teclado: KeyboardType,
    onCambio: (String) -> Unit,
    modifier: Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BordeTarjeta),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = titulo, color = TextoOscuro, fontSize = 12.sp)
            BasicTextField(
                value = valor,
                onValueChange = onCambio,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = teclado),
                textStyle = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro,
                    textAlign = TextAlign.Center
                ),
                decorationBox = { campo ->
                    if (valor.isEmpty()) {
                        Text(
                            text = ejemplo,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrisTexto.copy(alpha = 0.35f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    campo()
                },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ChipDiagnostico(diagnostico: Diagnostico, onQuitar: () -> Unit) {
    Surface(color = AzulPrimario, shape = RoundedCornerShape(8.dp)) {
        Row(modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${diagnostico.descripcion} ${diagnostico.codigo}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                Icons.Filled.Close,
                contentDescription = "Quitar",
                tint = Color.White,
                modifier = Modifier.size(18.dp).clickable(onClick = onQuitar)
            )
        }
    }
}
