package io.github.snaider777.memorama.juego

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PartidaMemoriaTest {

    private val imagenes = listOf("a", "b", "c")

    private fun partidaOrdenada(jugadores: Int = 1, inicial: Int = 0) =
        PartidaMemoria(imagenes, jugadores, inicial) { it }

    @Test
    fun `crea dos cartas ocultas por cada imagen`() {
        val partida = partidaOrdenada()

        assertEquals(6, partida.cartas.size)
        assertEquals(3, partida.totalParejas)
        assertEquals(listOf(0, 0, 1, 1, 2, 2), partida.cartas.map { it.par })
        assertTrue(partida.cartas.all { it.estado == EstadoCarta.OCULTA })
    }

    @Test
    fun `la mezcla por defecto conserva todas las cartas`() {
        val partida = PartidaMemoria(imagenes)

        assertEquals(listOf(0, 0, 1, 1, 2, 2), partida.cartas.map { it.par }.sorted())
    }

    @Test
    fun `voltear la primera carta la deja visible`() {
        val partida = partidaOrdenada()

        val resultado = partida.voltear(0)

        assertEquals(ResultadoVolteo.PrimeraCarta(0), resultado)
        assertEquals(EstadoCarta.VISIBLE, partida.cartas[0].estado)
        assertFalse(partida.esperandoComparacion)
    }

    @Test
    fun `voltear la misma carta dos veces se ignora`() {
        val partida = partidaOrdenada()
        partida.voltear(0)

        assertEquals(ResultadoVolteo.Ignorado, partida.voltear(0))
    }

    @Test
    fun `no permite voltear una tercera carta antes de comparar`() {
        val partida = partidaOrdenada()
        partida.voltear(0)

        assertEquals(ResultadoVolteo.SegundaCarta(2), partida.voltear(2))
        assertTrue(partida.esperandoComparacion)
        assertEquals(ResultadoVolteo.Ignorado, partida.voltear(4))
        assertEquals(EstadoCarta.OCULTA, partida.cartas[4].estado)
    }

    @Test
    fun `un indice fuera del tablero se ignora`() {
        val partida = partidaOrdenada()

        assertEquals(ResultadoVolteo.Ignorado, partida.voltear(99))
        assertEquals(ResultadoVolteo.Ignorado, partida.voltear(-1))
    }

    @Test
    fun `una pareja suma punto al jugador en turno y conserva el turno`() {
        val partida = partidaOrdenada(jugadores = 2, inicial = 1)
        partida.voltear(0)
        partida.voltear(1)

        val resultado = partida.resolver()

        assertEquals(ResultadoComparacion.Pareja(0, 1, jugador = 1, tableroCompleto = false), resultado)
        assertEquals(listOf(0, 1), partida.parejasPorJugador)
        assertEquals(1, partida.turno)
        assertEquals(EstadoCarta.EMPAREJADA, partida.cartas[0].estado)
        assertEquals(EstadoCarta.EMPAREJADA, partida.cartas[1].estado)
    }

    @Test
    fun `un fallo oculta las cartas y pasa el turno al rival`() {
        val partida = partidaOrdenada(jugadores = 2, inicial = 0)
        partida.voltear(0)
        partida.voltear(2)

        val resultado = partida.resolver()

        assertEquals(ResultadoComparacion.Fallo(0, 2, siguienteTurno = 1), resultado)
        assertEquals(1, partida.turno)
        assertEquals(listOf(0, 0), partida.parejasPorJugador)
        assertEquals(EstadoCarta.OCULTA, partida.cartas[0].estado)
        assertEquals(EstadoCarta.OCULTA, partida.cartas[2].estado)
    }

    @Test
    fun `con un solo jugador el turno nunca cambia`() {
        val partida = partidaOrdenada()
        partida.voltear(0)
        partida.voltear(2)

        val resultado = partida.resolver()

        assertEquals(ResultadoComparacion.Fallo(0, 2, siguienteTurno = 0), resultado)
        assertEquals(0, partida.turno)
    }

    @Test
    fun `una carta emparejada no se puede volver a voltear`() {
        val partida = partidaOrdenada()
        partida.voltear(0)
        partida.voltear(1)
        partida.resolver()

        assertEquals(ResultadoVolteo.Ignorado, partida.voltear(0))
    }

    @Test
    fun `cuenta movimientos y detecta el tablero completo`() {
        val partida = partidaOrdenada()
        partida.voltear(0)
        partida.voltear(2)
        partida.resolver()

        val resultados = (0..2).map { par ->
            partida.voltear(par * 2)
            partida.voltear(par * 2 + 1)
            partida.resolver()
        }

        assertEquals(4, partida.movimientos)
        assertTrue(partida.completada)
        assertEquals(3, partida.parejasEncontradas)
        assertEquals(true, (resultados.last() as ResultadoComparacion.Pareja).tableroCompleto)
        assertEquals(false, (resultados.first() as ResultadoComparacion.Pareja).tableroCompleto)
    }

    @Test(expected = IllegalStateException::class)
    fun `comparar sin dos cartas visibles lanza error`() {
        partidaOrdenada().resolver()
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rechaza un jugador inicial fuera de rango`() {
        PartidaMemoria(imagenes, jugadores = 2, jugadorInicial = 2)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rechaza mas de dos jugadores`() {
        PartidaMemoria(imagenes, jugadores = 3)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rechaza una partida sin imagenes`() {
        PartidaMemoria(emptyList())
    }
}
