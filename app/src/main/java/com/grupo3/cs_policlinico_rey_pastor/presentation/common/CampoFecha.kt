package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoCampo
import java.time.LocalDate

private const val MILIS_POR_DIA = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFecha(
    etiqueta: String,
    fecha: String,
    onFechaChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    soloFuturas: Boolean = false,
    soloPasadas: Boolean = false,
    fondo: Color = FondoCampo
) {
    var abierto by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = if (fecha.isBlank()) "" else formatearFechaCorta(fecha),
            onValueChange = {},
            readOnly = true,
            label = if (etiqueta.isBlank()) null else ({ Text(etiqueta) }),
            placeholder = if (etiqueta.isBlank()) ({ Text("dd/mm/aaaa") }) else null,
            trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = true,
            shape = formaCampo,
            colors = coloresCampoRelleno(fondo),
            modifier = Modifier.fillMaxWidth()
        )
        Box(modifier = Modifier.matchParentSize().clickable { abierto = true })
    }

    if (abierto) {
        val hoy = LocalDate.now().toEpochDay()
        val inicial = runCatching { LocalDate.parse(fecha).toEpochDay() * MILIS_POR_DIA }.getOrNull()
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = inicial,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val dia = utcTimeMillis / MILIS_POR_DIA
                    return when {
                        soloFuturas -> dia >= hoy
                        soloPasadas -> dia <= hoy
                        else -> true
                    }
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let {
                        onFechaChange(LocalDate.ofEpochDay(it / MILIS_POR_DIA).toString())
                    }
                    abierto = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}
