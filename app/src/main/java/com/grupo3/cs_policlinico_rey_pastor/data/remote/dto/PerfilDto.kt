package com.grupo3.cs_policlinico_rey_pastor.data.remote.dto

import com.grupo3.cs_policlinico_rey_pastor.domain.model.Perfil

data class PerfilDto(
    val rol: String?,
    val dni: String?,
    val nombres: String?,
    val apellidos: String?,
    val nombresCompletos: String?,
    val fechaNacimiento: String?,
    val edad: Int?,
    val historiaClinicaNro: String?,
    val cmp: String?,
    val especialidadNombre: String?,
    val fotoUrl: String?,
    val celular: String?,
    val correo: String?
) {
    fun toDomain(): Perfil {
        return Perfil(
            rol = rol.orEmpty(),
            dni = dni.orEmpty(),
            nombres = nombres.orEmpty(),
            apellidos = apellidos.orEmpty(),
            nombresCompletos = nombresCompletos ?: "${nombres.orEmpty()} ${apellidos.orEmpty()}".trim(),
            fechaNacimiento = fechaNacimiento.orEmpty(),
            edad = edad ?: 0,
            historiaClinicaNro = historiaClinicaNro.orEmpty(),
            cmp = cmp.orEmpty(),
            especialidadNombre = especialidadNombre.orEmpty(),
            fotoUrl = fotoUrl.orEmpty(),
            celular = celular.orEmpty(),
            correo = correo.orEmpty()
        )
    }
}
