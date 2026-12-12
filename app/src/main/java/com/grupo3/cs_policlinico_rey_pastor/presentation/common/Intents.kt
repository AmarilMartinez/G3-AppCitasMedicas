package com.grupo3.cs_policlinico_rey_pastor.presentation.common

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

fun abrirEnlace(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
}

fun llamarPoliclinico(context: Context, telefono: String) {
    val numero = telefono.filter { it.isDigit() || it == '+' }
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$numero".toUri())) }
}
