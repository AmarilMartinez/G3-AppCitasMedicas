package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p01c_recuperar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonSuave
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFormulario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.BordeTarjeta
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun P01cRecuperarSheet(onCerrar: () -> Unit, viewModel: P01cRecuperarViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val cerrar = {
        viewModel.reiniciar()
        onCerrar()
    }

    ModalBottomSheet(onDismissRequest = cerrar, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Recuperar contraseña",
                    color = TextoOscuro,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = cerrar) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = GrisTexto)
                }
            }
            Text(
                text = "Ingresa tu correo o celular registrado y te enviaremos un código",
                color = GrisTexto,
                fontSize = 15.sp
            )
            CampoFormulario(
                etiqueta = "Correo o celular",
                valor = uiState.usuario,
                onCambio = viewModel::onUsuarioChange,
                placeholder = "Ej: maria.flores@correo.com o 987654321"
            )
            if (!uiState.codigoEnviado) {
                uiState.error?.let { Text(text = it, color = RojoError, fontSize = 13.sp) }
            }
            BotonSuave(
                texto = if (uiState.codigoEnviado) "Reenviar código" else "Enviar código",
                onClick = viewModel::enviarCodigo
            )

            if (uiState.codigoEnviado) {
                HorizontalDivider(color = BordeTarjeta)
                uiState.mensaje?.let { Text(text = it, color = GrisTexto, fontSize = 14.sp) }
                uiState.codigoDemo?.let {
                    Text(text = "Código de prueba: $it", color = VerdeConfirmacion, fontWeight = FontWeight.Bold)
                }
                CampoFormulario(
                    etiqueta = "Código de 6 dígitos",
                    valor = uiState.codigo,
                    onCambio = viewModel::onCodigoChange,
                    placeholder = "000000",
                    teclado = KeyboardType.Number
                )
                CampoFormulario(
                    etiqueta = "Nueva contraseña",
                    valor = uiState.nuevaPassword,
                    onCambio = viewModel::onNuevaPasswordChange,
                    placeholder = "Mínimo 8 caracteres",
                    esPassword = true
                )
                uiState.error?.let { Text(text = it, color = RojoError, fontSize = 13.sp) }
                BotonPrincipal(
                    texto = "Guardar nueva contraseña",
                    onClick = { viewModel.guardarPassword(cerrar) },
                    cargando = uiState.isLoading
                )
            }
        }
    }
}
