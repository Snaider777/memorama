package io.github.snaider777.memorama.juego

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.min

data class DisposicionTablero(
    val columnas: Int,
    val filas: Int,
    val anchoCarta: Int,
    val altoCarta: Int
)

object CalculadoraTablero {

    const val PROPORCION_CARTA = 0.75

    fun calcular(
        totalCartas: Int,
        anchoDisponible: Int,
        altoDisponible: Int,
        separacion: Int,
        anchoMaximo: Int = Int.MAX_VALUE,
        proporcion: Double = PROPORCION_CARTA
    ): DisposicionTablero {
        require(totalCartas > 0) { "El tablero necesita cartas" }
        require(anchoDisponible > 0 && altoDisponible > 0) { "El área del tablero debe ser positiva" }
        return (1..totalCartas)
            .map { columnas -> disposicionPara(columnas, totalCartas, anchoDisponible, altoDisponible, separacion, anchoMaximo, proporcion) }
            .maxWith(compareBy<DisposicionTablero> { it.anchoCarta }.thenBy { -abs(it.columnas - it.filas) })
    }

    private fun disposicionPara(
        columnas: Int,
        totalCartas: Int,
        anchoDisponible: Int,
        altoDisponible: Int,
        separacion: Int,
        anchoMaximo: Int,
        proporcion: Double
    ): DisposicionTablero {
        val filas = ceil(totalCartas / columnas.toDouble()).toInt()
        val limitePorAncho = anchoDisponible / columnas - separacion
        val limitePorAlto = ((altoDisponible / filas - separacion) * proporcion).toInt()
        val ancho = min(min(limitePorAncho, limitePorAlto), anchoMaximo).coerceAtLeast(1)
        return DisposicionTablero(columnas, filas, ancho, (ancho / proporcion).toInt())
    }
}
