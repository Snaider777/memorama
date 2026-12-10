package io.github.snaider777.memorama.juego

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraTableroTest {

    private fun assertCabe(disposicion: DisposicionTablero, total: Int, ancho: Int, alto: Int, separacion: Int) {
        assertTrue("faltan celdas: $disposicion", disposicion.columnas * disposicion.filas >= total)
        assertTrue("desborda a lo ancho: $disposicion", disposicion.columnas * (disposicion.anchoCarta + separacion) <= ancho)
        assertTrue("desborda a lo alto: $disposicion", disposicion.filas * (disposicion.altoCarta + separacion) <= alto)
        assertTrue("carta sin tamaño: $disposicion", disposicion.anchoCarta > 0 && disposicion.altoCarta > 0)
    }

    @Test
    fun `treinta cartas caben en un telefono sin desbordar`() {
        val disposicion = CalculadoraTablero.calcular(30, 1000, 1500, 21)

        assertCabe(disposicion, 30, 1000, 1500, 21)
        assertEquals(5, disposicion.columnas)
        assertEquals(6, disposicion.filas)
    }

    @Test
    fun `respeta la proporcion vertical de las cartas`() {
        val disposicion = CalculadoraTablero.calcular(20, 1080, 1700, 16)

        assertEquals((disposicion.anchoCarta / CalculadoraTablero.PROPORCION_CARTA).toInt(), disposicion.altoCarta)
        assertTrue(disposicion.altoCarta > disposicion.anchoCarta)
    }

    @Test
    fun `pocas cartas no superan el ancho maximo`() {
        val disposicion = CalculadoraTablero.calcular(6, 1000, 1500, 20, anchoMaximo = 300)

        assertTrue(disposicion.anchoCarta <= 300)
        assertCabe(disposicion, 6, 1000, 1500, 20)
    }

    @Test
    fun `un area apaisada prefiere mas columnas que filas`() {
        val disposicion = CalculadoraTablero.calcular(12, 1600, 600, 10)

        assertTrue(disposicion.columnas > disposicion.filas)
        assertCabe(disposicion, 12, 1600, 600, 10)
    }

    @Test
    fun `todas las rondas y dificultades caben en pantallas pequenas y grandes`() {
        val pantallas = listOf(680 to 900, 1000 to 1500, 1400 to 2400)
        val totales = (ReglasJuego.PAREJAS_POR_RONDA + Dificultad.entries.map { it.parejas }).map { it * 2 }

        pantallas.forEach { (ancho, alto) ->
            totales.forEach { total ->
                assertCabe(CalculadoraTablero.calcular(total, ancho, alto, 16), total, ancho, alto, 16)
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rechaza un tablero sin cartas`() {
        CalculadoraTablero.calcular(0, 100, 100, 8)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rechaza un area sin espacio`() {
        CalculadoraTablero.calcular(4, 0, 100, 8)
    }
}
