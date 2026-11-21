package com.example.juegomemoria.data

data class RecordPartida(
    val usuarioId: Long,
    val tiempoSegundos: Int,
    val movimientos: Int,
    val parejas: Int,
    val fecha: String
)

data class PosicionRanking(
    val nombre: String,
    val tiempoSegundos: Int,
    val movimientos: Int,
    val fecha: String
)
