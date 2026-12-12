package com.grupo3.cs_policlinico_rey_pastor.domain.model

data class BandejaNotificaciones(
    val avisos: List<Notificacion>,
    val noLeidas: Int
)
