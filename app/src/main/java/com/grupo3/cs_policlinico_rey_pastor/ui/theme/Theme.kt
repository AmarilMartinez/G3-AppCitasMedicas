package com.grupo3.cs_policlinico_rey_pastor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColoresCitaSmart = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Color.White,
    secondary = VerdeConfirmacion,
    onSecondary = Color.White,
    secondaryContainer = FondoChip,
    onSecondaryContainer = AzulPrimario,
    background = FondoApp,
    surface = Color.White,
    error = RojoError
)

@Composable
fun CitaSmartTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColoresCitaSmart,
        typography = Typography,
        content = content
    )
}
