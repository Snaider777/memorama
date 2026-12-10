package io.github.snaider777.memorama.util

object Validaciones {

    const val LONGITUD_MINIMA_CONTRASENA = 6

    private val PATRON_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")
    private val PATRON_USUARIO = Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ0-9_ ]{3,20}$")

    fun normalizarCorreo(correo: String): String = correo.trim().lowercase()

    fun correoValido(correo: String): Boolean = PATRON_CORREO.matches(correo.trim())

    fun usuarioValido(usuario: String): Boolean = PATRON_USUARIO.matches(usuario.trim())

    fun contrasenaValida(contrasena: String): Boolean = contrasena.length >= LONGITUD_MINIMA_CONTRASENA
}
