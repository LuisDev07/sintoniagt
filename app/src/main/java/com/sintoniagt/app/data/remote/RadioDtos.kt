package com.sintoniagt.app.data.remote

import com.sintoniagt.app.data.model.Emisora
import com.google.gson.annotations.SerializedName

/**
 * Respuesta de Radio-Browser para una emisora. Los campos son anulables porque
 * Gson puede dejar en null cualquier campo ausente o nulo en el JSON.
 */
data class EmisoraDto(
    @SerializedName("stationuuid") val stationuuid: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("url_resolved") val urlResolved: String? = null,
    @SerializedName("favicon") val favicon: String? = null,
    @SerializedName("tags") val tags: String? = null,
    @SerializedName("state") val state: String? = null,
    @SerializedName("votes") val votes: Int? = null,
    @SerializedName("codec") val codec: String? = null,
    @SerializedName("bitrate") val bitrate: Int? = null
)

fun EmisoraDto.aEmisora(): Emisora = Emisora(
    uuid = stationuuid.orEmpty().trim(),
    nombre = name.orEmpty().trim(),
    urlStream = urlResolved.orEmpty().trim(),
    logoUrl = favicon.orEmpty().trim(),
    tags = tags.orEmpty()
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct(),
    departamento = state.orEmpty().trim(),
    votos = votes ?: 0,
    codec = codec.orEmpty().trim(),
    bitrate = bitrate ?: 0
)
