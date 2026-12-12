package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01b_registro

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFecha
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFormulario
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01_login.MarcaCitaSmart
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01c_recuperar.P01cRecuperarSheet
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoChip
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun P01bRegistroScreen(
    onRegistrado: (String) -> Unit,
    onVolver: () -> Unit,
    viewModel: P01bRegistroViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var mostrarRecuperar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(color = FondoChip, shape = RoundedCornerShape(50)) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocalHospital, contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Policlínico Rey Pastor • Lima, Perú", color = AzulPrimario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            MarcaCitaSmart()
            Text(text = "Crear mi cuenta", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            CampoFormulario(
                etiqueta = "DNI",
                valor = uiState.dni,
                onCambio = viewModel::onDniChange,
                placeholder = "Ej: 42819034",
                icono = Icons.Outlined.Badge,
                error = uiState.errorDni,
                teclado = KeyboardType.Number,
                obligatorio = true,
                fondo = Color.White
            )
            if (uiState.dniRegistrado) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    color = AzulPrimario,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { mostrarRecuperar = true }
                )
            }
        }
        CampoFormulario(
            etiqueta = "Nombres",
            valor = uiState.nombres,
            onCambio = viewModel::onNombresChange,
            placeholder = "Ej: María Elena",
            icono = Icons.Outlined.PersonOutline,
            obligatorio = true,
            fondo = Color.White
        )
        CampoFormulario(
            etiqueta = "Apellidos",
            valor = uiState.apellidos,
            onCambio = viewModel::onApellidosChange,
            placeholder = "Ej: Flores Gómez",
            icono = Icons.Outlined.Groups,
            obligatorio = true,
            fondo = Color.White
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            EtiquetaObligatoria("Fecha de nacimiento")
            CampoFecha(
                etiqueta = "",
                fecha = uiState.fechaNacimiento,
                onFechaChange = viewModel::onFechaNacimientoChange,
                soloPasadas = true,
                fondo = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
        }
        CampoFormulario(
            etiqueta = "Celular",
            valor = uiState.celular,
            onCambio = viewModel::onCelularChange,
            placeholder = "Ej: 987654321",
            icono = Icons.Outlined.Smartphone,
            error = uiState.errorCelular,
            teclado = KeyboardType.Phone,
            obligatorio = true,
            fondo = Color.White
        )
        CampoFormulario(
            etiqueta = "Correo electrónico",
            valor = uiState.correo,
            onCambio = viewModel::onCorreoChange,
            placeholder = "Ej: maria.flores@correo.com",
            icono = Icons.Outlined.MailOutline,
            error = uiState.errorCorreo,
            teclado = KeyboardType.Email,
            obligatorio = true,
            fondo = Color.White
        )
        CampoFormulario(
            etiqueta = "Contraseña",
            valor = uiState.password,
            onCambio = viewModel::onPasswordChange,
            placeholder = "Mínimo 8 caracteres",
            icono = Icons.Outlined.Lock,
            error = uiState.errorPassword,
            esPassword = true,
            obligatorio = true,
            fondo = Color.White
        )

        Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = uiState.consentimiento,
                    onCheckedChange = viewModel::onConsentimientoChange,
                    colors = CheckboxDefaults.colors(checkedColor = AzulPrimario)
                )
                Text(
                    text = buildAnnotatedString {
                        append("Acepto el tratamiento de mis datos personales según la ")
                        withStyle(SpanStyle(color = AzulPrimario, fontWeight = FontWeight.Bold)) { append("Ley N.° 29733") }
                        withStyle(SpanStyle(color = RojoError)) { append(" *") }
                    },
                    fontSize = 14.sp,
                    color = TextoOscuro
                )
            }
        }

        uiState.errorGeneral?.let { Text(text = it, color = RojoError, fontSize = 13.sp) }

        BotonPrincipal(
            texto = "Registrarme",
            onClick = { viewModel.registrar(onRegistrado) },
            enabled = uiState.consentimiento,
            cargando = uiState.isLoading
        )
        if (!uiState.consentimiento) {
            Text(
                text = "Acepta el tratamiento de datos para continuar",
                color = GrisTexto,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
        Text(
            text = buildAnnotatedString {
                append("¿Ya tienes cuenta? ")
                withStyle(SpanStyle(color = AzulPrimario, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) {
                    append("Inicia sesión")
                }
            },
            fontSize = 16.sp,
            color = TextoOscuro,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable(onClick = onVolver)
                .padding(8.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    if (mostrarRecuperar) {
        P01cRecuperarSheet(onCerrar = { mostrarRecuperar = false })
    }
}

@Composable
private fun EtiquetaObligatoria(texto: String) {
    Text(
        text = buildAnnotatedString {
            append(texto)
            withStyle(SpanStyle(color = RojoError)) { append(" *") }
        },
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = TextoOscuro
    )
}
