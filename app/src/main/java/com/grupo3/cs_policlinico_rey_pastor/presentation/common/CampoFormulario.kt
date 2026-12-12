package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoLavanda
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun CampoFormulario(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    icono: ImageVector? = null,
    error: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    obligatorio: Boolean = false,
    fondo: Color = FondoLavanda,
    lineas: Int = 1,
    extraEtiqueta: @Composable (() -> Unit)? = null
) {
    var verPassword by remember { mutableStateOf(false) }
    val hayError = error != null

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (etiqueta.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append(etiqueta)
                        if (obligatorio) withStyle(SpanStyle(color = RojoError)) { append(" *") }
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextoOscuro
                )
                extraEtiqueta?.invoke()
            }
        }
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            placeholder = { Text(placeholder, color = GrisTexto.copy(alpha = 0.8f), maxLines = lineas, overflow = TextOverflow.Ellipsis) },
            leadingIcon = icono?.let { { Icon(it, contentDescription = null, tint = if (hayError) RojoError else AzulBoton) } },
            trailingIcon = when {
                hayError -> ({ Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = RojoError) })
                esPassword -> ({
                    IconButton(onClick = { verPassword = !verPassword }) {
                        Icon(
                            imageVector = if (verPassword) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                            contentDescription = "Mostrar contraseña",
                            tint = GrisTexto
                        )
                    }
                })
                else -> null
            },
            isError = hayError,
            singleLine = lineas == 1,
            minLines = lineas,
            visualTransformation = if (esPassword && !verPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (esPassword) KeyboardType.Password else teclado),
            shape = formaCampo,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = fondo,
                focusedContainerColor = fondo,
                errorContainerColor = RosaFondo,
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = AzulBoton,
                errorBorderColor = RojoError,
                unfocusedTextColor = TextoOscuro,
                focusedTextColor = TextoOscuro
            ),
            modifier = Modifier.fillMaxWidth()
        )
        error?.let { Text(text = it, color = RojoError, fontSize = 13.sp) }
    }
}
