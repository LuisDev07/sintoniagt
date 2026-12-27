package com.sintoniagt.app.data.local

import android.content.Context
import com.sintoniagt.app.data.remote.EmisoraDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

/**
 * Caché local del catálogo de emisoras en un archivo JSON dentro de filesDir.
 * Permite mostrar la última lista aunque no haya conexión.
 */
class CatalogoCache(context: Context, private val gson: Gson) {

    private val archivo = File(context.applicationContext.filesDir, "catalogo_gt.json")

    fun leer(): List<EmisoraDto> {
        if (!archivo.exists()) return emptyList()
        return runCatching {
            val tipo = object : TypeToken<List<EmisoraDto>>() {}.type
            val lista: List<EmisoraDto>? = gson.fromJson(archivo.readText(), tipo)
            lista.orEmpty().filterNotNull()
        }.getOrDefault(emptyList())
    }

    fun guardar(emisoras: List<EmisoraDto>) {
        try {
            archivo.writeText(gson.toJson(emisoras))
        } catch (_: Exception) {
            // Si no se puede escribir la caché, la app sigue funcionando con la API.
        }
    }
}
