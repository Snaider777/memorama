package io.github.snaider777.memorama.data

data class RecordPartida(
    val usuarioId: Long,
    val tiempoSegundos: Int,
    val movimientos: Int,
    val parejas: Int,
    val fecha: String
)

data class MejorMarca(
    val tiempoSegundos: Int,
    val movimientos: Int
)

data class PosicionRanking(
    val nombre: String,
    val tiempoSegundos: Int,
    val movimientos: Int,
    val fecha: String
)
