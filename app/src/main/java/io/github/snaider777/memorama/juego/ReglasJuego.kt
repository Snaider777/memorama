package io.github.snaider777.memorama.juego

enum class Dificultad(val parejas: Int) {
    FACIL(6),
    MEDIO(10),
    DIFICIL(15);

    companion object {
        fun desdeParejas(parejas: Int): Dificultad = entries.firstOrNull { it.parejas == parejas } ?: FACIL
    }
}

object ReglasJuego {

    val PAREJAS_POR_RONDA: List<Int> = listOf(3, 4, 5, 6, 8, 10, 12)

    val TOTAL_RONDAS: Int = PAREJAS_POR_RONDA.size

    fun parejasDeRonda(ronda: Int): Int = PAREJAS_POR_RONDA[(ronda - 1).coerceIn(0, TOTAL_RONDAS - 1)]

    fun sumarMarcadores(acumulado: List<Int>, ronda: List<Int>): List<Int> =
        acumulado.zip(ronda) { total, parcial -> total + parcial }

    fun ganador(marcador: List<Int>): Int? = when {
        marcador.size < 2 -> null
        marcador[0] > marcador[1] -> 0
        marcador[1] > marcador[0] -> 1
        else -> null
    }
}
