package com.sintoniagt.app.radio

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/**
 * Servicio en primer plano que mantiene el reproductor vivo cuando la app
 * queda en segundo plano o la pantalla se apaga. Media3 muestra la notificación
 * con los controles de play/pausa y la sesión en la pantalla de bloqueo.
 *
 * El servicio está `exported` para que los controles del sistema (notificación,
 * Bluetooth, Android Auto, Asistente) puedan conectarse. `onConnectAsync`
 * rechaza a cualquier controlador que no sea de confianza (otra app cualquiera
 * del teléfono no puede ni leer ni controlar la sesión).
 */
@OptIn(UnstableApi::class)
class RadioPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    private val callback = object : MediaSession.Callback {
        override fun onConnectAsync(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): ListenableFuture<MediaSession.ConnectionResult> {
            if (!controller.isTrusted) {
                return Futures.immediateFuture(MediaSession.ConnectionResult.reject())
            }
            return Futures.immediateFuture(
                MediaSession.ConnectionResult.AcceptedResultBuilder(session, controller).build()
            )
        }
    }

    override fun onCreate() {
        super.onCreate()

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(RadioMediaSourceFactory(this))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        mediaSession = MediaSession.Builder(this, player)
            .setCallback(callback)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        val sigueSonando = player != null && player.playWhenReady &&
            player.mediaItemCount > 0 && player.playbackState != Player.STATE_ENDED
        if (!sigueSonando) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.let { session ->
            session.player.release()
            session.release()
        }
        mediaSession = null
        super.onDestroy()
    }
}
