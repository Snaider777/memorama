package io.github.snaider777.memorama.data.api

data class EntradaCatalogo(val id: Int, val nombre: String, val archivo: String)

data class CatalogoCartas(val version: Int, val cartas: List<EntradaCatalogo>?)

data class CartaDto(val id: Int, val nombre: String, val imagen: String)

data class RespuestaCartas(val total: Int, val cartas: List<CartaDto>?)
