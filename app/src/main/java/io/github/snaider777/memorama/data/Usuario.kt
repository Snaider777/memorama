package io.github.snaider777.memorama.data

data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String
)

sealed interface ResultadoRegistro {
    data class Exito(val usuario: Usuario) : ResultadoRegistro
    data object CorreoEnUso : ResultadoRegistro
    data object NombreEnUso : ResultadoRegistro
    data object Error : ResultadoRegistro
}
