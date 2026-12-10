package io.github.snaider777.memorama.data

import android.content.Context
import androidx.core.content.edit

class SesionGuardada(context: Context) {

    private val preferencias = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun guardar(usuario: Usuario) = preferencias.edit { putLong(CLAVE_USUARIO, usuario.id) }

    fun usuarioId(): Long? = preferencias.getLong(CLAVE_USUARIO, SIN_USUARIO).takeIf { it > 0 }

    fun cerrar() = preferencias.edit { remove(CLAVE_USUARIO) }

    private companion object {
        const val ARCHIVO = "sesion"
        const val CLAVE_USUARIO = "usuario_id"
        const val SIN_USUARIO = -1L
    }
}
