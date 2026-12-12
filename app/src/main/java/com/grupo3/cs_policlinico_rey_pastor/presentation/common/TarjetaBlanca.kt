package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta

@Composable
fun TarjetaBlanca(
    modifier: Modifier = Modifier,
    fondo: Color = Color.White,
    borde: Color = BordeTarjeta,
    grosorBorde: Dp = 1.dp,
    espacio: Dp = 8.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val modificador = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = fondo),
        border = BorderStroke(grosorBorde, borde),
        modifier = modificador.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(espacio),
            content = content
        )
    }
}
