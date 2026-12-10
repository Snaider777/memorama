package io.github.snaider777.memorama.juego

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasJuegoTest {

    @Test
    fun `el torneo tiene siete rondas con dificultad creciente`() {
        val rondas = ReglasJuego.PAREJAS_POR_RONDA

        assertEquals(7, ReglasJuego.TOTAL_RONDAS)
        assertEquals(rondas.sorted(), rondas)
        assertEquals(rondas.size, rondas.toSet().size)
        assertTrue(rondas.last() in 11..15)
    }

    @Test
    fun `devuelve las parejas de cada ronda y acota los extremos`() {
        assertEquals(3, ReglasJuego.parejasDeRonda(1))
        assertEquals(12, ReglasJuego.parejasDeRonda(7))
        assertEquals(3, ReglasJuego.parejasDeRonda(0))
        assertEquals(12, ReglasJuego.parejasDeRonda(99))
    }

    @Test
    fun `suma el marcador de la ronda al acumulado`() {
        assertEquals(listOf(3, 7), ReglasJuego.sumarMarcadores(listOf(2, 3), listOf(1, 4)))
    }

    @Test
    fun `decide ganador o empate`() {
        assertEquals(0, ReglasJuego.ganador(listOf(5, 3)))
        assertEquals(1, ReglasJuego.ganador(listOf(2, 6)))
        assertNull(ReglasJuego.ganador(listOf(4, 4)))
        assertNull(ReglasJuego.ganador(listOf(4)))
    }

    @Test
    fun `convierte parejas en dificultad con valor por defecto`() {
        assertEquals(Dificultad.MEDIO, Dificultad.desdeParejas(10))
        assertEquals(Dificultad.DIFICIL, Dificultad.desdeParejas(15))
        assertEquals(Dificultad.FACIL, Dificultad.desdeParejas(99))
    }
}
