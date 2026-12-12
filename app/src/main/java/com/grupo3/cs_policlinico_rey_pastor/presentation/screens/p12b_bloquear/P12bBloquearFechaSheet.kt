package com.grupo3.cs_policlinico_rey_pastor.presentation.screens.p12b_bloquear

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.BotonPrincipal
import com.grupo3.cs_policlinico_rey_pastor.presentation.common.CampoFecha
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.GrisTexto
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun P12bBloquearFechaSheet(
    onCerrar: () -> Unit,
    onBloqueada: (Int) -> Unit,
    viewModel: P12bBloquearFechaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cerrar = {
        viewModel.reiniciar()
        onCerrar()
    }

    ModalBottomSheet(onDismissRequest = cerrar, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Bloquear una fecha", color = AzulPrimario, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Las citas de ese día quedarán afectadas y los pacientes recibirán un aviso para reprogramar. El bloqueo no se puede deshacer.",
                color = GrisTexto
            )
            CampoFecha(
                etiqueta = "Fecha",
                fecha = uiState.fecha,
                onFechaChange = viewModel::onFechaChange,
                soloFuturas = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.motivo,
                onValueChange = viewModel::onMotivoChange,
                label = { Text("Motivo") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            uiState.error?.let { Text(text = it, color = RojoError, fontSize = 13.sp) }
            BotonPrincipal(
                texto = "Confirmar bloqueo",
                onClick = { viewModel.confirmar(onBloqueada) },
                cargando = uiState.isLoading,
                color = RojoError
            )
        }
    }
}
