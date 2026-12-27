package com.sintoniagt.app.data.model

/**
 * Versión más reciente publicada en GitHub, solo cuando es mayor que la
 * versión instalada de la app.
 */
data class Actualizacion(
    val versionCode: Int,
    val versionName: String
)
