package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01_login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFormulario
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LogoCitaSmart
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01c_recuperar.P01cRecuperarSheet
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro

@Composable
fun P01LoginScreen(
    onLoginExitoso: (String) -> Unit,
    onRegistrarse: () -> Unit,
    viewModel: P01LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var mostrarRecuperar by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        MarcaCitaSmart()
        Spacer(modifier = Modifier.height(8.dp))

        TarjetaBlanca(espacio = 14.dp) {
            Text(text = "Iniciar sesión", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            CampoFormulario(
                etiqueta = "DNI, correo o celular",
                valor = uiState.usuario,
                onCambio = viewModel::onUsuarioChange,
                placeholder = "Ej: 42819034 o maria.flores@correo.com"
            )
            CampoFormulario(
                etiqueta = "Contraseña",
                valor = uiState.password,
                onCambio = viewModel::onPasswordChange,
                placeholder = "Ingresa tu contraseña",
                esPassword = true,
                extraEtiqueta = {
                    Text(
                        text = "¿Olvidaste tu contraseña?",
                        color = AzulBoton,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { mostrarRecuperar = true }
                    )
                }
            )
            uiState.error?.let { Text(text = it, color = RojoError, fontSize = 13.sp) }
            BotonPrincipal(
                texto = "Ingresar",
                onClick = { viewModel.ingresar(onLoginExitoso) },
                cargando = uiState.isLoading,
                iconoFinal = Icons.AutoMirrored.Filled.ArrowForward
            )
        }

        Text(
            text = buildAnnotatedString {
                append("¿No tienes cuenta?  ")
                withStyle(SpanStyle(color = AzulPrimario, fontWeight = FontWeight.Bold)) { append("Regístrate") }
            },
            fontSize = 16.sp,
            color = TextoOscuro,
            modifier = Modifier.clickable(onClick = onRegistrarse).padding(8.dp)
        )
        Text(
            text = "Si eres médico, ingresa con la cuenta que te asignó el policlínico",
            color = GrisTexto,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (mostrarRecuperar) {
        P01cRecuperarSheet(onCerrar = { mostrarRecuperar = false })
    }
}

@Composable
fun MarcaCitaSmart() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        LogoCitaSmart(tamano = 48)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextoOscuro)) { append("Cita") }
                    withStyle(SpanStyle(color = AzulBoton)) { append("Smart") }
                },
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "POLICLÍNICO REY PASTOR", color = GrisTexto, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
