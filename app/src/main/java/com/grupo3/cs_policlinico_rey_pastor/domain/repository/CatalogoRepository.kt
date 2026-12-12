package com.grupo3.cs_policlinico_rey_pastor.domain.repository

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Disponibilidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Especialidad
import com.grupo3.cs_policlinico_rey_pastor.domain.model.ListaMedicos

interface CatalogoRepository {
    suspend fun getEspecialidades(modalidad: String?): Result<List<Especialidad>>
    suspend fun getMedicos(especialidadId: String?, modalidad: String?, busqueda: String?): Result<ListaMedicos>
    suspend fun getDisponibilidad(medicoId: String, modalidad: String, desde: String?, hasta: String?): Result<Disponibilidad>
}
