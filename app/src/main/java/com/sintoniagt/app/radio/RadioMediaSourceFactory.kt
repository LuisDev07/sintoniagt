package com.sintoniagt.app.radio

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.hls.playlist.DefaultHlsPlaylistParserFactory
import androidx.media3.exoplayer.hls.playlist.HlsMediaPlaylist
import androidx.media3.exoplayer.hls.playlist.HlsMultivariantPlaylist
import androidx.media3.exoplayer.hls.playlist.HlsPlaylist
import androidx.media3.exoplayer.hls.playlist.HlsPlaylistParserFactory
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.ParsingLoadable
import java.io.InputStream

/**
 * Fábrica de fuentes de reproducción que corrige los manifiestos HLS de
 * Chapin Radio (Éxitos 90.9 FM y Galaxia La Picosa 88.5 FM). Esos manifiestos
 * maestros traen `EXT-X-CONTENT-STEERING` con un `PATHWAY-ID` por variante, una
 * estructura que Media3 rechaza con "The set of available pathway IDs is
 * inconsistent among variant redundant groups". El parser elimina esas marcas
 * para que Media3 elija la variante por ancho de banda como en un HLS normal.
 */
@OptIn(UnstableApi::class)
class RadioMediaSourceFactory(context: Context) : MediaSource.Factory {

    private val appContext = context.applicationContext
    private val porDefecto = DefaultMediaSourceFactory(appContext)
    private val hls = HlsMediaSource.Factory(DefaultDataSource.Factory(appContext))
        .setPlaylistParserFactory(ParserHlsSinContentSteering())

    override fun setDrmSessionManagerProvider(
        drmSessionManagerProvider: DrmSessionManagerProvider
    ): MediaSource.Factory = apply {
        porDefecto.setDrmSessionManagerProvider(drmSessionManagerProvider)
        hls.setDrmSessionManagerProvider(drmSessionManagerProvider)
    }

    override fun setLoadErrorHandlingPolicy(
        loadErrorHandlingPolicy: LoadErrorHandlingPolicy
    ): MediaSource.Factory = apply {
        porDefecto.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
        hls.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
    }

    override fun getSupportedTypes(): IntArray = porDefecto.supportedTypes

    override fun createMediaSource(mediaItem: MediaItem): MediaSource {
        val config = mediaItem.localConfiguration
        val tipo = if (config == null) {
            C.CONTENT_TYPE_OTHER
        } else {
            Util.inferContentTypeForUriAndMimeType(config.uri, config.mimeType)
        }
        return if (tipo == C.CONTENT_TYPE_HLS) {
            hls.createMediaSource(mediaItem)
        } else {
            porDefecto.createMediaSource(mediaItem)
        }
    }
}

/** Envuelve el parser HLS por defecto y limpia las marcas de content steering. */
@OptIn(UnstableApi::class)
internal class ParserHlsSinContentSteering : HlsPlaylistParserFactory {

    private val base = DefaultHlsPlaylistParserFactory()

    override fun createPlaylistParser(): ParsingLoadable.Parser<HlsPlaylist> =
        LimpiadorContentSteering(base.createPlaylistParser())

    override fun createPlaylistParser(
        multivariantPlaylist: HlsMultivariantPlaylist,
        previousMediaPlaylist: HlsMediaPlaylist?
    ): ParsingLoadable.Parser<HlsPlaylist> =
        LimpiadorContentSteering(
            base.createPlaylistParser(multivariantPlaylist, previousMediaPlaylist)
        )
}

@OptIn(UnstableApi::class)
private class LimpiadorContentSteering(
    private val delegado: ParsingLoadable.Parser<HlsPlaylist>
) : ParsingLoadable.Parser<HlsPlaylist> {

    override fun parse(uri: Uri, inputStream: InputStream): HlsPlaylist {
        val original = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val limpio = limpiarContentSteering(original)
        return delegado.parse(uri, limpio.byteInputStream(Charsets.UTF_8))
    }
}

/**
 * Quita las líneas `#EXT-X-CONTENT-STEERING` y los atributos `PATHWAY-ID`
 * de un manifiesto HLS. El resto del texto queda igual.
 */
internal fun limpiarContentSteering(manifiesto: String): String {
    if (!manifiesto.contains("#EXT-X-CONTENT-STEERING") &&
        !manifiesto.contains("PATHWAY-ID=")
    ) {
        return manifiesto
    }
    return manifiesto.lineSequence()
        .filterNot { it.trimStart().startsWith("#EXT-X-CONTENT-STEERING") }
        .joinToString("\n") { linea -> REGEX_PATHWAY_ID.replace(linea, "") }
}

private val REGEX_PATHWAY_ID = Regex(""",?\s*PATHWAY-ID="[^"]*"""")
