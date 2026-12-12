package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    cargando: Boolean = false,
    color: Color = AzulPrimario,
    icono: ImageVector? = null,
    iconoFinal: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(52.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        } else {
            if (icono != null) {
                Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = texto, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (iconoFinal != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = iconoFinal, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun BotonSuave(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    icono: ImageVector? = null,
    colorTexto: Color = AzulPrimario,
    fondo: Color = FondoChip,
    borde: Color? = null
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = fondo, contentColor = colorTexto),
        border = borde?.let { BorderStroke(1.dp, it) },
        shape = RoundedCornerShape(12.dp),
        elevation = null,
        modifier = modifier.height(48.dp)
    ) {
        if (icono != null) {
            Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = texto, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}
