package com.sintoniagt.app.data.repository

import androidx.core.net.toUri
import com.sintoniagt.app.data.local.CatalogoCache
import com.sintoniagt.app.data.local.CatalogoCuradoLocal
import com.sintoniagt.app.data.local.FavoritosDataStore
import com.sintoniagt.app.data.model.Emisora
import com.sintoniagt.app.data.remote.EmisoraDto
import com.sintoniagt.app.data.remote.RadioApi
import com.sintoniagt.app.data.remote.aEmisora
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class RadioRepository(
    private val api: RadioApi,
    private val cache: CatalogoCache,
    private val favoritosDataStore: FavoritosDataStore,
    private val catalogoCurado: CatalogoCuradoLocal? = null
) {
    val favoritos: Flow<Set<String>> = favoritosDataStore.favoritos

    /**
     * Primero intenta la API; si falla o viene vacía, usa el catálogo en caché.
     * En ambos casos se combinan las emisoras curadas locales (como Éxitos 90.9 FM
     * y Galaxia La Picosa 88.5 FM) para asegurar que siempre estén disponibles.
     */
    suspend fun obtenerEmisoras(): Result<List<Emisora>> {
        val curadas = catalogoCurado?.leer().orEmpty()
        val remotas = runCatching { api.emisorasDeGuatemala() }.getOrNull()
        if (remotas != null) {
            cache.guardar(remotas)
            val emisoras = mapear(curadas + remotas)
            if (emisoras.isNotEmpty()) return Result.success(emisoras)
        }

        val cacheadas = mapear(curadas + cache.leer())
        return if (cacheadas.isNotEmpty()) {
            Result.success(cacheadas)
        } else {
            Result.failure(IOException("No se pudieron cargar las emisoras"))
        }
    }

    suspend fun toggleFavorito(uuid: String) = favoritosDataStore.toggle(uuid)

    private fun mapear(dtos: List<EmisoraDto>): List<Emisora> {
        val vistos = HashSet<String>()
        return dtos.asSequence()
            .map { it.aEmisora() }
            .mapNotNull { emisora ->
                // El stream debe ser http(s) con host válido; si no, la emisora se descarta.
                val stream = urlPermitida(emisora.urlStream, ESQUEMAS_STREAM)
                    ?: return@mapNotNull null
                // El logo solo se acepta por HTTPS; si viene en http u otro esquema se
                // ignora y la interfaz muestra las iniciales.
                val logo = urlPermitida(emisora.logoUrl, ESQUEMAS_LOGO).orEmpty()
                val valida = emisora.uuid.isNotBlank() &&
                    emisora.nombre.isNotBlank() &&
                    vistos.add(emisora.uuid)
                if (valida) emisora.copy(urlStream = stream, logoUrl = logo) else null
            }
            .toList()
    }

    /** Devuelve la URL si su esquema está permitido y tiene host; si no, null. */
    private fun urlPermitida(url: String, esquemas: Set<String>): String? {
        if (url.isBlank()) return null
        val uri = runCatching { url.toUri() }.getOrNull() ?: return null
        val esquema = uri.scheme?.lowercase()
        return if (esquema in esquemas && !uri.host.isNullOrBlank()) url else null
    }

    private companion object {
        val ESQUEMAS_STREAM = setOf("http", "https")
        val ESQUEMAS_LOGO = setOf("https")
    }
}
