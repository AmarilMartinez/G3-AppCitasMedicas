package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip

@Composable
fun AvatarIniciales(
    nombre: String,
    tamano: Dp = 48.dp,
    forma: Shape = CircleShape,
    fondo: Color = FondoChip,
    colorTexto: Color = AzulPrimario
) {
    val iniciales = nombre.split(" ")
        .filter { it.isNotBlank() && !it.endsWith(".") }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    Box(
        modifier = Modifier.size(tamano).background(fondo, forma),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciales,
            color = colorTexto,
            fontWeight = FontWeight.Bold,
            fontSize = (tamano.value / 2.6f).sp
        )
    }
}
