package io.github.snaider777.memorama.data

import io.github.snaider777.memorama.data.api.ClienteApiInterna
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class RepositorioCartasTest {

    private val repositorio = RepositorioCartas(
        ClienteApiInterna.crearApi { ruta -> File("src/main/assets", ruta).readText() }
    )

    private fun pedir(cantidad: Int): Result<List<String>> {
        val resultado = AtomicReference<Result<List<String>>>()
        val listo = CountDownLatch(1)
        repositorio.obtenerImagenes(cantidad) {
            resultado.set(it)
            listo.countDown()
        }
        assertTrue("la API interna no respondió", listo.await(5, TimeUnit.SECONDS))
        return resultado.get()
    }

    @Test
    fun `entrega exactamente las imagenes pedidas sin repetir`() {
        val imagenes = pedir(5).getOrThrow()

        assertEquals(5, imagenes.size)
        assertEquals(5, imagenes.toSet().size)
        assertTrue(imagenes.all { it.startsWith("file:///android_asset/cartas/") })
    }

    @Test
    fun `informa un error si se piden mas cartas de las disponibles`() {
        assertTrue(pedir(40).isFailure)
    }
}
