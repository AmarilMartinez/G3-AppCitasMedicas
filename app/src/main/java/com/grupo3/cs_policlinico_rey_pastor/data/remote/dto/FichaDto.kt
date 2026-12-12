package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.AtencionPrevia
import com.grupo3.cs_policlinico_rey_pastor.domain.model.FichaPaciente
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Paciente

data class FichaDto(
    val paciente: PacienteDto?,
    val cita: CitaDto?,
    val atencion: AtencionDto?,
    val historial: List<AtencionPreviaDto>?
) {
    fun toDomain(): FichaPaciente? {
        if (paciente == null || cita == null) return null
        return FichaPaciente(
            paciente = paciente.toDomain(),
            cita = cita.toDomain(),
            atencion = atencion?.toDomain(),
            historial = historial.orEmpty().map { it.toDomain() }
        )
    }
}

data class PacienteDto(
    val pacienteId: String?,
    val nombres: String?,
    val apellidos: String?,
    val edad: Int?,
    val fechaNacimiento: String?,
    val historiaClinicaNro: String?,
    val celular: String?
) {
    fun toDomain(): Paciente {
        return Paciente(
            id = pacienteId.orEmpty(),
            nombres = nombres.orEmpty(),
            apellidos = apellidos.orEmpty(),
            edad = edad ?: 0,
            fechaNacimiento = fechaNacimiento.orEmpty(),
            historiaClinicaNro = historiaClinicaNro.orEmpty(),
            celular = celular.orEmpty()
        )
    }
}

data class AtencionPreviaDto(
    val citaId: String?,
    val fecha: String?,
    val medicoNombre: String?,
    val especialidadNombre: String?,
    val diagnosticosCie10: List<DiagnosticoDto>?,
    val indicacionesReceta: String?
) {
    fun toDomain(): AtencionPrevia {
        return AtencionPrevia(
            citaId = citaId.orEmpty(),
            fecha = fecha.orEmpty(),
            medicoNombre = medicoNombre.orEmpty(),
            especialidadNombre = especialidadNombre.orEmpty(),
            diagnosticos = diagnosticosCie10.orEmpty().map { it.toDomain() },
            indicacionesReceta = indicacionesReceta.orEmpty()
        )
    }
}
