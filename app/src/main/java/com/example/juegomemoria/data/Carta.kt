package com.example.juegomemoria.data

data class Carta(
    val par: Int,
    val url: String,
    var volteada: Boolean = false,
    var emparejada: Boolean = false
)
