package com.sintoniagt.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "favoritos_sintonia_gt")

/**
 * Favoritos guardados solo en el dispositivo (sin cuenta).
 * Se almacena el conjunto de stationuuid marcados con corazón.
 */
class FavoritosDataStore(context: Context) {

    private val appContext = context.applicationContext

    val favoritos: Flow<Set<String>> = appContext.dataStore.data
        .map { prefs -> prefs[CLAVE_FAVORITOS] ?: emptySet() }

    suspend fun toggle(uuid: String) {
        appContext.dataStore.edit { prefs ->
            val actuales = prefs[CLAVE_FAVORITOS] ?: emptySet()
            prefs[CLAVE_FAVORITOS] = if (uuid in actuales) actuales - uuid else actuales + uuid
        }
    }

    private companion object {
        val CLAVE_FAVORITOS = stringSetPreferencesKey("emisoras_favoritas")
    }
}
