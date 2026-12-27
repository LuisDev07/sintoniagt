package com.sintoniagt.app.data.repository

import com.google.gson.Gson
import com.sintoniagt.app.data.model.Actualizacion
import com.sintoniagt.app.data.remote.ConfiguracionGitHub
import com.sintoniagt.app.data.remote.VersionRemotaDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Consulta `versiones.json` en GitHub y devuelve una actualización solo cuando
 * la versión remota es más nueva que la instalada. Cualquier error (sin red,
 * 404, JSON inválido, timeout) se trata como "no hay actualización": la app
 * nunca muestra un error por esta comprobación.
 */
class VersionesRepository(
    private val cliente: OkHttpClient = crearCliente(),
    private val gson: Gson = Gson(),
    private val urlVersiones: String = ConfiguracionGitHub.URL_VERSIONES
) {
    suspend fun buscarActualizacion(versionCodeActual: Int): Actualizacion? =
        withContext(Dispatchers.IO) {
            try {
                val solicitud = Request.Builder()
                    .url(urlVersiones)
                    .header("User-Agent", USER_AGENT)
                    .header("Cache-Control", "no-cache")
                    .build()

                cliente.newCall(solicitud).execute().use { respuesta ->
                    if (!respuesta.isSuccessful) return@use null
                    evaluarVersionRemota(
                        cuerpo = respuesta.body?.string().orEmpty(),
                        versionCodeActual = versionCodeActual,
                        gson = gson
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }

    private companion object {
        const val USER_AGENT = "SintoniaGT/1.0 (Android)"

        fun crearCliente(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .build()
    }
}

/**
 * Compara el JSON remoto con el `versionCode` instalado. Solo hay actualización
 * si el remoto es mayor y trae un `versionName` no vacío.
 */
internal fun evaluarVersionRemota(
    cuerpo: String,
    versionCodeActual: Int,
    gson: Gson = Gson()
): Actualizacion? {
    val remota = runCatching {
        gson.fromJson(cuerpo, VersionRemotaDto::class.java)
    }.getOrNull() ?: return null

    val versionCode = remota.versionCode ?: return null
    val versionName = remota.versionName?.trim().orEmpty()
    return if (versionCode > versionCodeActual && versionName.isNotBlank()) {
        Actualizacion(versionCode = versionCode, versionName = versionName)
    } else {
        null
    }
}
