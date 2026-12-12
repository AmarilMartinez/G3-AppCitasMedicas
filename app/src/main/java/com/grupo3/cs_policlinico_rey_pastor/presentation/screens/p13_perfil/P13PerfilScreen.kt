package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p13_perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonSuave
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.ChipEtiqueta
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.EtiquetaCampo
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.LoadingScreen
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.TarjetaBlanca
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.coloresCampoBlanco
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.formaCampo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulBoton
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.FondoCampo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaBorde
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RosaFondo
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.TextoOscuro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeClaro
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeOscuro
import kotlinx.coroutines.delay

@Composable
fun P13PerfilScreen(viewModel: P13PerfilViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    val perfil = uiState.perfil
    if (uiState.isLoading || perfil == null) {
        LoadingScreen()
        return
    }
    val esMedico = perfil.rol == "MEDICO"
    val desplazamiento = rememberScrollState()

    LaunchedEffect(uiState.confirmarSalida) {
        if (uiState.confirmarSalida) {
            delay(150)
            desplazamiento.animateScrollTo(desplazamiento.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(desplazamiento)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TarjetaBlanca(espacio = 10.dp) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Datos Personales", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                    Text(
                        text = if (esMedico) "Información de su cuenta de médico" else "Información de su expediente de paciente",
                        fontSize = 13.sp,
                        color = GrisTexto
                    )
                }
                if (esMedico) {
                    ChipEtiqueta(texto = "Médico · CMP ${perfil.cmp}", color = VerdeOscuro, fondo = VerdeClaro)
                } else {
                    ChipEtiqueta(texto = "Paciente", color = AzulPrimario, fondo = AzulClaro)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            EtiquetaCampo(texto = "DNI", noEditable = true)
            CampoBloqueado(valor = perfil.dni)
            EtiquetaCampo(texto = "Nombres y apellidos", noEditable = true)
            CampoBloqueado(valor = perfil.nombresCompletos)
            if (esMedico) {
                EtiquetaCampo(texto = "Especialidad", noEditable = true)
                CampoBloqueado(valor = perfil.especialidadNombre)
            }

            EtiquetaCampo(texto = "Celular / WhatsApp")
            CampoEditable(
                valor = uiState.celular,
                onCambio = viewModel::onCelularChange,
                error = uiState.errorCelular,
                icono = Icons.Outlined.Smartphone,
                teclado = KeyboardType.Phone
            )
            EtiquetaCampo(texto = "Correo electrónico")
            CampoEditable(
                valor = uiState.correo,
                onCambio = viewModel::onCorreoChange,
                error = uiState.errorCorreo,
                icono = Icons.Outlined.MailOutline,
                teclado = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(6.dp))
            BotonPrincipal(
                texto = "Guardar cambios",
                onClick = viewModel::guardar,
                cargando = uiState.guardando,
                color = AzulBoton,
                icono = Icons.Outlined.Save
            )
        }

        BotonSuave(
            texto = "Cerrar sesión",
            onClick = { viewModel.pedirCerrarSesion(true) },
            icono = Icons.AutoMirrored.Outlined.Logout,
            colorTexto = RojoError,
            fondo = RosaFondo,
            borde = RosaBorde
        )

        if (uiState.confirmarSalida) {
            TarjetaBlanca(borde = RosaBorde, grosorBorde = 1.5.dp, espacio = 12.dp) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier.size(40.dp).background(RosaFondo, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = RojoError)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "¿Deseas cerrar sesión?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                        Text(
                            text = "Tendrás que volver a ingresar con tu DNI para gestionar tus citas médicas.",
                            color = GrisTexto,
                            fontSize = 14.sp
                        )
                    }
                }
                BotonPrincipal(
                    texto = "Cerrar sesión",
                    onClick = viewModel::cerrarSesion,
                    color = RojoError,
                    icono = Icons.Filled.Check
                )
                BotonSuave(texto = "Cancelar", onClick = { viewModel.pedirCerrarSesion(false) }, colorTexto = TextoOscuro)
            }
        }
    }
}

@Composable
private fun CampoBloqueado(valor: String) {
    Surface(color = FondoCampo, shape = formaCampo, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = valor,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoOscuro.copy(alpha = 0.75f),
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Filled.Lock, contentDescription = "No editable", tint = GrisTexto.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun CampoEditable(
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    icono: ImageVector,
    teclado: KeyboardType
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = { Icon(icono, contentDescription = null, tint = GrisTexto) },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        singleLine = true,
        shape = formaCampo,
        colors = coloresCampoBlanco(),
        textStyle = TextStyle(fontSize = 17.sp),
        modifier = Modifier.fillMaxWidth()
    )
}
