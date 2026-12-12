package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import androidx.compose.ui.graphics.Color
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AmbarAfectada
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.AzulPrimario
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.NaranjaNoAsistio
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.RojoError
import com.grupo3.cs_policlinico_rey_pastor.ui.theme.VerdeConfirmacion
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.Locale

private val diasCortos = listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom")
private val mesesCortos = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "set", "oct", "nov", "dic")

fun formatearFechaLarga(fecha: String): String {
    val dia = runCatching { LocalDate.parse(fecha) }.getOrNull() ?: return fecha
    return "${diasCortos[dia.dayOfWeek.value - 1]} ${dia.dayOfMonth} ${mesesCortos[dia.monthValue - 1]} ${dia.year}"
}

private val diasLargos = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
private val mesesLargos = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "setiembre", "octubre", "noviembre", "diciembre"
)

fun formatearFechaMedia(fecha: String): String {
    val dia = runCatching { LocalDate.parse(fecha) }.getOrNull() ?: return fecha
    return String.format(Locale.US, "%02d %s %d", dia.dayOfMonth, mesesCortos[dia.monthValue - 1], dia.year)
}

fun formatearFechaCompleta(fecha: String, conAnio: Boolean = true): String {
    val dia = runCatching { LocalDate.parse(fecha) }.getOrNull() ?: return fecha
    val texto = "${diasLargos[dia.dayOfWeek.value - 1]} ${dia.dayOfMonth} de ${mesesLargos[dia.monthValue - 1]}"
    return if (conAnio) "$texto de ${dia.year}" else texto
}

fun formatearFechaCorta(fecha: String): String {
    val dia = runCatching { LocalDate.parse(fecha) }.getOrNull() ?: return fecha
    return String.format(Locale.US, "%02d/%02d/%d", dia.dayOfMonth, dia.monthValue, dia.year)
}

fun formatearHora(hora: String): String {
    val partes = hora.split(":")
    val horas = partes.getOrNull(0)?.toIntOrNull() ?: return hora
    val minutos = partes.getOrNull(1) ?: "00"
    val sufijo = if (horas < 12) "a. m." else "p. m."
    val horas12 = if (horas % 12 == 0) 12 else horas % 12
    return "$horas12:$minutos $sufijo"
}

fun formatearFechaHoraIso(fechaHora: String): String {
    val momento = runCatching { OffsetDateTime.parse(fechaHora) }.getOrNull() ?: return fechaHora
    val hora = String.format(Locale.US, "%02d:%02d", momento.hour, momento.minute)
    return "${formatearFechaCorta(momento.toLocalDate().toString())} · ${formatearHora(hora)}"
}

fun formatearPrecio(precio: Double): String = String.format(Locale.US, "S/ %.2f", precio)

fun textoModalidad(modalidad: String): String {
    return if (modalidad == "TELECONSULTA") "Teleconsulta" else "Presencial"
}

fun textoEstado(estado: String, paraMedico: Boolean = false): String {
    return when (estado) {
        "CONFIRMADA" -> if (paraMedico) "Pendiente" else "Confirmada"
        "ATENDIDA" -> "Atendida"
        "NO_ASISTIO" -> "No asistió"
        "CANCELADA" -> "Cancelada"
        "AFECTADA_BLOQUEO" -> "Requiere reprogramar"
        else -> estado
    }
}

fun colorEstado(estado: String): Color {
    return when (estado) {
        "ATENDIDA" -> VerdeConfirmacion
        "NO_ASISTIO" -> NaranjaNoAsistio
        "CANCELADA" -> RojoError
        "AFECTADA_BLOQUEO" -> AmbarAfectada
        else -> AzulPrimario
    }
}
