package com.grupo3.cs_policlinico_rey_pastor.data.local

import android.content.Context
import com.google.gson.Gson
import com.grupo3.cs_policlinico_rey_pastor.R
import com.grupo3.cs_policlinico_rey_pastor.data.remote.dto.DiagnosticoDto
import com.grupo3.cs_policlinico_rey_pastor.domain.model.Diagnostico
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.Normalizer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Cie10Local @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val diagnosticos: List<Diagnostico> by lazy {
        val texto = context.resources.openRawResource(R.raw.cie10).bufferedReader().use { it.readText() }
        Gson().fromJson(texto, Array<DiagnosticoDto>::class.java).map { it.toDomain() }
    }

    fun buscar(texto: String): List<Diagnostico> {
        val buscado = normalizar(texto)
        if (buscado.isBlank()) return emptyList()
        return diagnosticos.filter {
            normalizar(it.codigo).contains(buscado) || normalizar(it.descripcion).contains(buscado)
        }.take(8)
    }

    private fun normalizar(texto: String): String {
        return Normalizer.normalize(texto.lowercase().trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
    }
}
