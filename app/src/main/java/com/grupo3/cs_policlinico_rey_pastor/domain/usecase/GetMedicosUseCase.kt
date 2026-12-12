package com.grupo3.cs_policlinico_rey_pastor.domain.usecase

import com.grupo3.cs_policlinico_rey_pastor.domain.model.ListaMedicos
import com.grupo3.cs_policlinico_rey_pastor.domain.repository.CatalogoRepository
import javax.inject.Inject

class GetMedicosUseCase @Inject constructor(private val repository: CatalogoRepository) {
    suspend operator fun invoke(especialidadId: String?, modalidad: String?, busqueda: String?): Result<ListaMedicos> = repository.getMedicos(especialidadId, modalidad, busqueda)
}
