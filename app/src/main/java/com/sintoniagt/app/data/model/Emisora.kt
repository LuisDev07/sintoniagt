package com.sintoniagt.app.data.model

/**
 * Emisora ya mapeada y lista para la interfaz.
 */
data class Emisora(
    val uuid: String,
    val nombre: String,
    val urlStream: String,
    val logoUrl: String,
    val tags: List<String>,
    val departamento: String,
    val votos: Int,
    val codec: String,
    val bitrate: Int
) {
    /** Iniciales para el logo de respaldo cuando la emisora no tiene imagen. */
    val iniciales: String
        get() = nombre.split(" ")
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.first().isLetterOrDigit() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "R" }

    /** Texto secundario: géneros y departamento, p. ej. "Noticias · Música · Guatemala". */
    val detalle: String
        get() = buildList {
            val generos = tags.take(4).joinToString(" · ")
            if (generos.isNotBlank()) add(generos)
            if (departamento.isNotBlank()) add(departamento)
        }.joinToString(" · ")
}
