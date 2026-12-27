package com.sintoniagt.app.data.repository

import com.sintoniagt.app.data.model.Actualizacion
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference

class VersionesRepositoryTest {

    @Test
    fun `version remota mayor devuelve actualizacion`() {
        val resultado = evaluarVersionRemota(
            cuerpo = """{"versionCode": 2, "versionName": "1.1"}""",
            versionCodeActual = 1
        )
        assertEquals(Actualizacion(versionCode = 2, versionName = "1.1"), resultado)
    }

    @Test
    fun `version remota igual no genera actualizacion`() {
        val resultado = evaluarVersionRemota(
            cuerpo = """{"versionCode": 1, "versionName": "1.0"}""",
            versionCodeActual = 1
        )
        assertNull(resultado)
    }

    @Test
    fun `version remota menor no genera actualizacion`() {
        val resultado = evaluarVersionRemota(
            cuerpo = """{"versionCode": 1, "versionName": "1.0"}""",
            versionCodeActual = 2
        )
        assertNull(resultado)
    }

    @Test
    fun `json invalido o incompleto se ignora`() {
        val cuerpos = listOf(
            "",
            "esto no es json",
            "{}",
            """{"versionCode": 2}""",
            """{"versionCode": 2, "versionName": "   "}""",
            """{"versionCode": "dos", "versionName": "1.1"}"""
        )
        cuerpos.forEach { cuerpo ->
            assertNull(
                "Debe ignorar: $cuerpo",
                evaluarVersionRemota(cuerpo = cuerpo, versionCodeActual = 1)
            )
        }
    }

    @Test
    fun `repositorio lee versiones json por http y envia user agent sin cache`() = runBlocking {
        val userAgent = AtomicReference<String?>()
        val cacheControl = AtomicReference<String?>()
        val servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/versiones.json") { intercambio ->
            try {
                userAgent.set(intercambio.requestHeaders.getFirst("User-Agent"))
                cacheControl.set(intercambio.requestHeaders.getFirst("Cache-Control"))
                val bytes = """{"versionCode": 3, "versionName": "1.2"}""".toByteArray()
                intercambio.sendResponseHeaders(200, bytes.size.toLong())
                intercambio.responseBody.use { it.write(bytes) }
            } finally {
                intercambio.close()
            }
        }
        servidor.start()
        try {
            val repositorio = VersionesRepository(
                urlVersiones = "http://127.0.0.1:${servidor.address.port}/versiones.json"
            )
            val resultado = repositorio.buscarActualizacion(versionCodeActual = 1)

            assertEquals(Actualizacion(versionCode = 3, versionName = "1.2"), resultado)
            assertEquals("SintoniaGT/1.0 (Android)", userAgent.get())
            assertEquals("no-cache", cacheControl.get())
        } finally {
            servidor.stop(0)
        }
    }

    @Test
    fun `repositorio devuelve null ante error http`() = runBlocking {
        val servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/versiones.json") { intercambio ->
            try {
                intercambio.sendResponseHeaders(404, -1)
            } finally {
                intercambio.close()
            }
        }
        servidor.start()
        try {
            val repositorio = VersionesRepository(
                urlVersiones = "http://127.0.0.1:${servidor.address.port}/versiones.json"
            )
            assertNull(repositorio.buscarActualizacion(versionCodeActual = 1))
        } finally {
            servidor.stop(0)
        }
    }

    @Test
    fun `repositorio devuelve null si no hay conexion`() = runBlocking {
        val repositorio = VersionesRepository(
            urlVersiones = "http://127.0.0.1:1/versiones.json"
        )
        assertNull(repositorio.buscarActualizacion(versionCodeActual = 1))
    }
}
