package io.github.snaider777.memorama.juego

enum class EstadoCarta { OCULTA, VISIBLE, EMPAREJADA }

data class Carta(
    val par: Int,
    val imagen: String,
    val estado: EstadoCarta = EstadoCarta.OCULTA
)
