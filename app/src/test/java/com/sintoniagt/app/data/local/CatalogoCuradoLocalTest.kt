package com.sintoniagt.app.data.local

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogoCuradoLocalTest {

    @Test
    fun `lee emisoras curadas desde un json valido`() {
        val json = """
            [
              {
                "stationuuid": "local-1",
                "name": "Emisora Local",
                "url": "https://ejemplo.gt/stream",
                "url_resolved": "https://ejemplo.gt/stream",
                "favicon": "https://ejemplo.gt/logo.png",
                "tags": "cumbia,Guatemala",
                "state": "Guatemala",
                "votes": 100,
                "codec": "AAC"
              }
            ]
        """.trimIndent()
        val catalogo = CatalogoCuradoLocal(
            abrirStream = { json.byteInputStream() },
            gson = Gson()
        )
        val emisoras = catalogo.leer()
        assertEquals(1, emisoras.size)
        assertEquals("local-1", emisoras[0].stationuuid)
        assertEquals("Emisora Local", emisoras[0].name)
        assertEquals("https://ejemplo.gt/stream", emisoras[0].urlResolved)
    }

    @Test
    fun `devuelve lista vacia cuando no hay stream o el json es invalido`() {
        val sinStream = CatalogoCuradoLocal(abrirStream = { null })
        val invalido = CatalogoCuradoLocal(abrirStream = { "{no es json".byteInputStream() })
        val vacio = CatalogoCuradoLocal(abrirStream = { "".byteInputStream() })
        assertTrue(sinStream.leer().isEmpty())
        assertTrue(invalido.leer().isEmpty())
        assertTrue(vacio.leer().isEmpty())
    }

    @Test
    fun `el catalogo incluido en la app contiene exitos y galaxia con streams https`() {
        val archivo = File("src/main/res/raw/emisoras_locales.json")
        assertTrue("Debe existir ${archivo.absolutePath}", archivo.exists())
        val catalogo = CatalogoCuradoLocal(abrirStream = { archivo.inputStream() }, gson = Gson())
        val emisoras = catalogo.leer()
        assertEquals(2, emisoras.size)
        val exitos = emisoras.single { it.stationuuid == "local-gt-exitos-909" }
        val galaxia = emisoras.single { it.stationuuid == "local-gt-galaxia-885" }
        assertEquals("Éxitos 90.9 FM", exitos.name)
        assertEquals("Galaxia La Picosa 88.5 FM", galaxia.name)
        assertTrue(exitos.urlResolved.orEmpty().startsWith("https://"))
        assertTrue(galaxia.urlResolved.orEmpty().startsWith("https://"))
    }
}
