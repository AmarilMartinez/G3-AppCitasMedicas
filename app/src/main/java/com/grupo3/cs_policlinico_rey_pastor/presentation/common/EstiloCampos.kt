package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeCampo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoCampo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

val formaCampo = RoundedCornerShape(12.dp)

@Composable
fun coloresCampoRelleno(fondo: Color = FondoCampo): TextFieldColors = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = fondo,
    focusedContainerColor = fondo,
    unfocusedBorderColor = Color.Transparent,
    focusedBorderColor = AzulBoton,
    unfocusedTextColor = TextoOscuro,
    focusedTextColor = TextoOscuro
)

@Composable
fun coloresCampoBlanco(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = Color.White,
    focusedContainerColor = Color.White,
    unfocusedBorderColor = BordeCampo,
    focusedBorderColor = AzulBoton,
    unfocusedTextColor = TextoOscuro,
    focusedTextColor = TextoOscuro
)

@Composable
fun EtiquetaCampo(texto: String, noEditable: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = texto, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextoOscuro, modifier = Modifier.weight(1f))
        if (noEditable) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = GrisTexto, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "No editable", fontSize = 12.sp, color = GrisTexto)
        }
    }
}
