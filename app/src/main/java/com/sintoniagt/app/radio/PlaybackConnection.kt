package com.sintoniagt.app.radio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.sintoniagt.app.data.model.Emisora
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackUiState(
    val emisoraId: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val error: String? = null
)

/**
 * Puente entre la interfaz y el RadioPlaybackService. La UI nunca toca el
 * ExoPlayer directamente: solo envía órdenes y observa el estado.
 */
class PlaybackConnection(context: Context) {

    private val appContext = context.applicationContext
    private var controller: MediaController? = null
    private var pendiente: Emisora? = null
    private var errorActual: String? = null

    private val _estado = MutableStateFlow(PlaybackUiState())
    val estado: StateFlow<PlaybackUiState> = _estado.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = actualizar()

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) errorActual = null
            actualizar()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = actualizar()

        override fun onPlayerError(error: PlaybackException) {
            errorActual = "No se pudo reproducir esta emisora. Puede que el stream no esté disponible."
            actualizar()
        }
    }

    /** Conecta la UI con el servicio (lo inicia si todavía no existe). */
    fun conectar() {
        if (controller != null) return

        val token = SessionToken(appContext, ComponentName(appContext, RadioPlaybackService::class.java))
        val futuro = MediaController.Builder(appContext, token).buildAsync()
        futuro.addListener({
            val nuevo = runCatching { futuro.get() }.getOrNull() ?: return@addListener
            controller = nuevo
            nuevo.addListener(listener)
            val pedida = pendiente
            pendiente = null
            if (pedida != null) reproducir(pedida) else actualizar()
        }, ContextCompat.getMainExecutor(appContext))
    }

    /** Carga una emisora en el reproductor y la pone a sonar. */
    fun reproducir(emisora: Emisora) {
        errorActual = null
        val c = controller
        if (c == null) {
            pendiente = emisora
            _estado.value = PlaybackUiState(emisoraId = emisora.uuid, isBuffering = true)
            return
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(emisora.nombre)
            .setArtist(emisora.detalle.ifBlank { "Radio en vivo" })
            .apply {
                if (emisora.logoUrl.isNotBlank()) setArtworkUri(Uri.parse(emisora.logoUrl))
            }
            .build()

        val item = MediaItem.Builder()
            .setMediaId(emisora.uuid)
            .setUri(emisora.urlStream)
            .setMediaMetadata(metadata)
            .build()

        _estado.value = PlaybackUiState(emisoraId = emisora.uuid, isBuffering = true)
        c.setMediaItem(item)
        c.prepare()
        c.play()
    }

    fun alternarPlayPause() {
        val c = controller ?: return
        if (c.isPlaying) {
            c.pause()
        } else {
            errorActual = null
            if (c.playbackState == Player.STATE_IDLE || c.playbackState == Player.STATE_ENDED) {
                c.prepare()
            }
            c.play()
            actualizar()
        }
    }

    fun reintentar() {
        val c = controller ?: return
        errorActual = null
        if (c.playbackState == Player.STATE_IDLE || c.playbackState == Player.STATE_ENDED) {
            c.prepare()
        }
        c.play()
        actualizar()
    }

    /** Se llama cuando la Activity se destruye; el servicio sigue sonando. */
    fun liberar() {
        controller?.removeListener(listener)
        controller?.release()
        controller = null
    }

    private fun actualizar() {
        val c = controller ?: return
        _estado.value = PlaybackUiState(
            emisoraId = c.currentMediaItem?.mediaId,
            isPlaying = c.isPlaying,
            isBuffering = c.playbackState == Player.STATE_BUFFERING,
            error = errorActual
        )
    }
}
