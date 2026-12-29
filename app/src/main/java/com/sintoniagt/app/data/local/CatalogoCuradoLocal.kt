package com.sintoniagt.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sintoniagt.app.R
import com.sintoniagt.app.data.remote.EmisoraDto
import java.io.InputStream

/**
 * Catálogo local curado de emisoras guatemaltecas que no están disponibles
 * en Radio-Browser (por ejemplo Éxitos 90.9 FM y Galaxia La Picosa 88.5 FM).
 * Se lee desde `res/raw/emisoras_locales.json`.
 */
class CatalogoCuradoLocal(
    private val abrirStream: () -> InputStream?,
    private val gson: Gson = Gson()
) {
    constructor(context: Context, gson: Gson = Gson()) : this(
        abrirStream = {
            runCatching {
                context.applicationContext.resources.openRawResource(R.raw.emisoras_locales)
            }.getOrNull()
        },
        gson = gson
    )

    fun leer(): List<EmisoraDto> {
        val stream = abrirStream() ?: return emptyList()
        return runCatching {
            stream.bufferedReader().use { reader ->
                val tipo = object : TypeToken<List<EmisoraDto>>() {}.type
                val lista: List<EmisoraDto>? = gson.fromJson(reader, tipo)
                lista.orEmpty().filterNotNull()
            }
        }.getOrDefault(emptyList())
    }
}
