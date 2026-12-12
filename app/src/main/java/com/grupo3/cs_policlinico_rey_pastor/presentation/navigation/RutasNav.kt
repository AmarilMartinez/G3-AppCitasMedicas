package com.grupo3.cs_policlinico_rey_pastor.presentation.navigation

import android.net.Uri

object RutasNav {
    const val P01_LOGIN = "p01_login"
    const val P01B_REGISTRO = "p01b_registro"
    const val P02_INICIO = "p02_inicio"
    const val P03_MEDICOS = "p03_medicos/{modalidad}"
    const val P04_HORARIO = "p04_horario/{medicoId}/{modalidad}?citaId={citaId}"
    const val P05_CONFIRMAR = "p05_confirmar/{medicoId}/{modalidad}/{fecha}/{hora}" +
        "?medicoNombre={medicoNombre}&especialidad={especialidad}&precio={precio}" +
        "&consultorio={consultorio}&indicaciones={indicaciones}"
    const val P06_MIS_CITAS = "p06_mis_citas"
    const val P07_HISTORIAL = "p07_historial"
    const val P08_AVISOS = "p08_avisos"
    const val P09_AGENDA = "p09_agenda"
    const val P10_FICHA = "p10_ficha/{pacienteId}/{citaId}"
    const val P11_ATENCION = "p11_atencion/{pacienteId}/{citaId}"
    const val P12_HORARIOS = "p12_horarios"
    const val P13_PERFIL = "p13_perfil"

    val rutasPrincipales = listOf(
        P02_INICIO, P06_MIS_CITAS, P07_HISTORIAL, P08_AVISOS, P09_AGENDA, P12_HORARIOS, P13_PERFIL
    )

    fun rutaInicio(rol: String): String = if (rol == "MEDICO") P09_AGENDA else P02_INICIO

    fun p03Medicos(modalidad: String) = "p03_medicos/$modalidad"

    fun p04Horario(medicoId: String, modalidad: String, citaId: String? = null): String {
        val ruta = "p04_horario/${Uri.encode(medicoId)}/$modalidad"
        return if (citaId != null) "$ruta?citaId=${Uri.encode(citaId)}" else ruta
    }

    fun p05Confirmar(
        medicoId: String,
        modalidad: String,
        fecha: String,
        hora: String,
        medicoNombre: String,
        especialidad: String,
        precio: Double,
        consultorio: String?,
        indicaciones: String
    ): String {
        return "p05_confirmar/${Uri.encode(medicoId)}/$modalidad/$fecha/${Uri.encode(hora)}" +
            "?medicoNombre=${Uri.encode(medicoNombre)}&especialidad=${Uri.encode(especialidad)}" +
            "&precio=$precio&consultorio=${Uri.encode(consultorio.orEmpty())}" +
            "&indicaciones=${Uri.encode(indicaciones)}"
    }

    fun p10Ficha(pacienteId: String, citaId: String) = "p10_ficha/${Uri.encode(pacienteId)}/${Uri.encode(citaId)}"

    fun p11Atencion(pacienteId: String, citaId: String) = "p11_atencion/${Uri.encode(pacienteId)}/${Uri.encode(citaId)}"

    fun getTitulo(ruta: String?): String {
        return when {
            ruta == null -> "CitaSmart"
            ruta.startsWith("p01b") -> "Crear cuenta"
            ruta.startsWith("p03") -> "Especialidades y médicos"
            ruta.startsWith("p04") -> "Fecha y horario"
            ruta.startsWith("p05") -> "CitaSmart"
            ruta == P06_MIS_CITAS -> "Mis citas"
            ruta == P07_HISTORIAL -> "Historial"
            ruta == P08_AVISOS -> "Avisos"
            ruta == P09_AGENDA -> "Mi agenda"
            ruta.startsWith("p10") -> "Ficha del paciente"
            ruta.startsWith("p11") -> "Registrar atención médica"
            ruta == P12_HORARIOS -> "Mis horarios"
            ruta == P13_PERFIL -> "Mi perfil"
            else -> "CitaSmart"
        }
    }
}
