package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun EstadoVacio(
    icono: ImageVector,
    titulo: String,
    mensaje: String? = null,
    textoBoton: String? = null,
    onBoton: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(72.dp).background(FondoChip, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icono, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(34.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoOscuro, textAlign = TextAlign.Center)
        mensaje?.let { Text(text = it, color = GrisTexto, fontSize = 14.sp, textAlign = TextAlign.Center) }
        if (textoBoton != null) {
            Spacer(modifier = Modifier.height(6.dp))
            BotonPrincipal(texto = textoBoton, onClick = onBoton, icono = Icons.Outlined.AddCircleOutline)
        }
    }
}
