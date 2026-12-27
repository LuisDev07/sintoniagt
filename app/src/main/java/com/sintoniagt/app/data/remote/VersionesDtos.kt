package com.sintoniagt.app.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Contenido de `versiones.json` en la raíz del repositorio. Los campos son
 * anulables para tolerar un archivo incompleto o con valores ausentes.
 */
data class VersionRemotaDto(
    @SerializedName("versionCode") val versionCode: Int? = null,
    @SerializedName("versionName") val versionName: String? = null
)
