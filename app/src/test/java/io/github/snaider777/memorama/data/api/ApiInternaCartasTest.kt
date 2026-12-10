package io.github.snaider777.memorama.data.api

import io.github.snaider777.memorama.juego.Dificultad
import io.github.snaider777.memorama.juego.ReglasJuego
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException

class ApiInternaCartasTest {

    private val lectorAssets: (String) -> String = { ruta -> File("src/main/assets", ruta).readText() }

    private val api = ClienteApiInterna.crearApi(lectorAssets)

    private fun llamar(interceptor: ServidorCartasInterceptor, peticion: Request) =
        OkHttpClient.Builder().addInterceptor(interceptor).build().newCall(peticion).execute()

    @Test
    fun `lista las cartas del catalogo real con uris de assets`() {
        val respuesta = api.listarCartas(6, false).execute()

        assertTrue(respuesta.isSuccessful)
        val cartas = respuesta.body()!!.cartas!!
        assertEquals(6, cartas.size)
        assertEquals(2, cartas.first().id)
        assertEquals("Dos", cartas.first().nombre)
        assertEquals("file:///android_asset/cartas/carta_02.jpg", cartas.first().imagen)
    }

    @Test
    fun `cada carta del catalogo tiene su imagen en assets y un id unico`() {
        val cartas = api.listarCartas(19, false).execute().body()!!.cartas!!

        assertEquals(19, cartas.size)
        assertEquals(cartas.size, cartas.map { it.id }.toSet().size)
        cartas.forEach {
            val archivo = File("src/main/assets", it.imagen.removePrefix("file:///android_asset/"))
            assertTrue("falta ${archivo.path}", archivo.isFile)
        }
    }

    @Test
    fun `el catalogo alcanza para la dificultad maxima y la ultima ronda`() {
        val total = api.listarCartas(19, false).execute().body()!!.total

        assertTrue(total >= Dificultad.entries.maxOf { it.parejas })
        assertTrue(total >= ReglasJuego.PAREJAS_POR_RONDA.max())
    }

    @Test
    fun `el modo aleatorio usa la funcion de mezcla`() {
        val interceptor = ServidorCartasInterceptor(lectorAssets) { it.reversed() }
        val peticion = Request.Builder().url("https://memorama.local/api/cartas?limite=2&aleatorio=true").build()

        val cuerpo = llamar(interceptor, peticion).body()!!.string()

        assertTrue(cuerpo, cuerpo.contains("\"id\":20"))
        assertTrue(cuerpo, cuerpo.contains("\"id\":19"))
    }

    @Test
    fun `pedir mas cartas de las que hay responde 400`() {
        assertEquals(400, api.listarCartas(50, true).execute().code())
        assertEquals(400, api.listarCartas(0, true).execute().code())
    }

    @Test
    fun `una ruta desconocida responde 404`() {
        val peticion = Request.Builder().url("https://memorama.local/api/otra").build()

        assertEquals(404, llamar(ServidorCartasInterceptor(lectorAssets), peticion).code())
    }

    @Test
    fun `un metodo distinto de GET responde 405`() {
        val peticion = Request.Builder()
            .url("https://memorama.local/api/cartas")
            .post(RequestBody.create(null, ""))
            .build()

        assertEquals(405, llamar(ServidorCartasInterceptor(lectorAssets), peticion).code())
    }

    @Test
    fun `un catalogo ilegible responde 500`() {
        val peticion = Request.Builder().url("https://memorama.local/api/cartas").build()

        assertEquals(500, llamar(ServidorCartasInterceptor({ "no es json" }), peticion).code())
        assertEquals(500, llamar(ServidorCartasInterceptor({ throw IOException("sin archivo") }), peticion).code())
    }
}
