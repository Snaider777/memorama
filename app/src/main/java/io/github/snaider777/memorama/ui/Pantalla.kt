package io.github.snaider777.memorama.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.bumptech.glide.Glide
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.api.ServidorCartasInterceptor
import io.github.snaider777.memorama.databinding.VistaAbanicoCartasBinding
import io.github.snaider777.memorama.juego.Dificultad
import io.github.snaider777.memorama.util.Validaciones
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

data class Jugador(val id: Long, val nombre: String)

object Extras {
    const val USUARIO_ID = "usuario_id"
    const val USUARIO_NOMBRE = "usuario_nombre"
    const val USUARIO_CORREO = "usuario_correo"
    const val RIVAL_ID = "rival_id"
    const val RIVAL_NOMBRE = "rival_nombre"
    const val PAREJAS = "parejas"
    const val PARA_JUGADOR_2 = "para_jugador_2"
    const val CORREO_REGISTRADO = "correo_registrado"
}

private const val SIN_ID = -1L

private val CARTAS_ABANICO = listOf("cartas/carta_07.jpg", "cartas/carta_20.jpg", "cartas/carta_10.jpg")

fun ComponentActivity.activarBordeABorde() {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    )
}

fun View.aplicarMargenesDeSistema() {
    val inicial = Insets.of(paddingLeft, paddingTop, paddingRight, paddingBottom)
    ViewCompat.setOnApplyWindowInsetsListener(this) { vista, insets ->
        val sistema = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()
        )
        vista.setPadding(
            inicial.left + sistema.left,
            inicial.top + sistema.top,
            inicial.right + sistema.right,
            inicial.bottom + sistema.bottom
        )
        insets
    }
}

fun VistaAbanicoCartasBinding.cargarCartas() {
    listOf(imgIzquierda, imgCentro, imgDerecha).zip(CARTAS_ABANICO).forEach { (vista, archivo) ->
        Glide.with(vista).load(ServidorCartasInterceptor.uriAsset(archivo)).centerCrop().into(vista)
    }
}

fun TextInputLayout.textoLimpio(): String = editText?.text?.toString()?.trim().orEmpty()

fun TextInputLayout.textoCrudo(): String = editText?.text?.toString().orEmpty()

fun TextInputLayout.limpiarErrorAlEscribir() {
    editText?.doAfterTextChanged { error = null }
}

fun EditText.alPulsarListo(accion: () -> Unit) {
    setOnEditorActionListener { _, idAccion, _ ->
        val listo = idAccion == EditorInfo.IME_ACTION_DONE
        if (listo) accion()
        listo
    }
}

fun Context.errorDeCorreo(correo: String): String? = when {
    correo.isEmpty() -> getString(R.string.error_correo_vacio)
    !Validaciones.correoValido(correo) -> getString(R.string.error_correo_invalido)
    else -> null
}

fun Context.validarAcceso(tilCorreo: TextInputLayout, tilContrasena: TextInputLayout): Boolean {
    tilCorreo.error = errorDeCorreo(tilCorreo.textoLimpio())
    tilContrasena.error = if (tilContrasena.textoCrudo().isEmpty()) getString(R.string.error_contrasena_vacia) else null
    return tilCorreo.error == null && tilContrasena.error == null
}

fun ComponentActivity.lanzadorDeRegistro(
    tilCorreo: TextInputLayout,
    tilContrasena: TextInputLayout
): ActivityResultLauncher<Intent> =
    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        val correo = resultado.data?.getStringExtra(Extras.CORREO_REGISTRADO)
        if (resultado.resultCode != Activity.RESULT_OK || correo == null) return@registerForActivityResult
        tilCorreo.editText?.setText(correo)
        tilContrasena.editText?.text?.clear()
        tilCorreo.error = null
        tilContrasena.error = null
        tilContrasena.editText?.requestFocus()
        Snackbar.make(tilCorreo, R.string.msg_cuenta_creada, Snackbar.LENGTH_LONG).show()
    }

fun Context.nombreDificultad(dificultad: Dificultad): String = getString(
    when (dificultad) {
        Dificultad.FACIL -> R.string.dificultad_facil
        Dificultad.MEDIO -> R.string.dificultad_medio
        Dificultad.DIFICIL -> R.string.dificultad_dificil
    }
)

fun formatearTiempo(segundos: Long): String =
    String.format(Locale.US, "%02d:%02d", segundos / 60, segundos % 60)

fun Intent.ponerJugador(claveId: String, claveNombre: String, jugador: Jugador): Intent =
    putExtra(claveId, jugador.id).putExtra(claveNombre, jugador.nombre)

fun Intent.leerJugador(claveId: String, claveNombre: String): Jugador? {
    val id = getLongExtra(claveId, SIN_ID)
    val nombre = getStringExtra(claveNombre)
    return if (id > 0 && !nombre.isNullOrBlank()) Jugador(id, nombre) else null
}
