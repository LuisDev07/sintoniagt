package com.sintoniagt.app.radio

import org.junit.Assert.assertEquals
import org.junit.Test

class RadioMediaSourceFactoryTest {

    @Test
    fun `quita content steering y pathway id del manifiesto`() {
        val manifiesto = listOf(
            "#EXTM3U",
            "#EXT-X-VERSION:6",
            "#EXT-X-CONTENT-STEERING:SERVER-URI=\"/steering/x.json\",PATHWAY-ID=\"a\"",
            "#EXT-X-STREAM-INF:BANDWIDTH=97832,CODECS=\"mp4a.40.2\",PATHWAY-ID=\"a\"",
            "https://cdn1/0/index.m3u8",
            "#EXT-X-STREAM-INF:BANDWIDTH=97816,CODECS=\"mp4a.40.2\",PATHWAY-ID=\"b\"",
            "https://cdn2/0/index.m3u8"
        ).joinToString("\n")

        val esperado = listOf(
            "#EXTM3U",
            "#EXT-X-VERSION:6",
            "#EXT-X-STREAM-INF:BANDWIDTH=97832,CODECS=\"mp4a.40.2\"",
            "https://cdn1/0/index.m3u8",
            "#EXT-X-STREAM-INF:BANDWIDTH=97816,CODECS=\"mp4a.40.2\"",
            "https://cdn2/0/index.m3u8"
        ).joinToString("\n")

        assertEquals(esperado, limpiarContentSteering(manifiesto))
    }

    @Test
    fun `deja intacto un manifiesto hls normal`() {
        val normal = "#EXTM3U\n#EXT-X-VERSION:3\n#EXTINF:6.0,\nsegmento.ts"
        assertEquals(normal, limpiarContentSteering(normal))
    }
}
