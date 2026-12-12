package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AmbarAfectada
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoAviso
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.NaranjaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.NaranjaNoAsistio
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeOscuro

@Composable
fun ChipEtiqueta(
    texto: String,
    color: Color,
    fondo: Color = color.copy(alpha = 0.12f),
    icono: ImageVector? = null
) {
    Surface(shape = RoundedCornerShape(50), color = fondo) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icono != null) {
                Icon(imageVector = icono, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(text = texto, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
fun ChipModalidad(modalidad: String) {
    if (modalidad == "TELECONSULTA") {
        ChipEtiqueta(texto = "Teleconsulta", color = VerdeOscuro, fondo = VerdeClaro, icono = Icons.Outlined.Videocam)
    } else {
        ChipEtiqueta(texto = "Presencial", color = AzulPrimario, fondo = AzulClaro, icono = Icons.Outlined.PersonOutline)
    }
}

@Composable
fun EtiquetaEstado(estado: String, paraMedico: Boolean = false) {
    val texto = textoEstado(estado, paraMedico)
    when (estado) {
        "ATENDIDA" -> ChipEtiqueta(texto, VerdeConfirmacion, VerdeFondo, Icons.Outlined.CheckCircle)
        "NO_ASISTIO" -> ChipEtiqueta(texto, NaranjaNoAsistio, NaranjaFondo, Icons.Outlined.PersonOff)
        "CANCELADA" -> ChipEtiqueta(texto, RojoError, RosaFondo, Icons.Outlined.Cancel)
        "AFECTADA_BLOQUEO" -> ChipEtiqueta(texto, AmbarAfectada, FondoAviso, Icons.Outlined.WarningAmber)
        else -> ChipEtiqueta(texto, AzulPrimario, AzulClaro, Icons.Outlined.Schedule)
    }
}
