package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.CodigoRecuperacion

data class RecuperarDto(
    val mensaje: String?,
    val codigoDemo: String?
) {
    fun toDomain(): CodigoRecuperacion {
        return CodigoRecuperacion(
            mensaje = mensaje.orEmpty(),
            codigoDemo = codigoDemo
        )
    }
}
