package io.github.snaider777.memorama.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.DatabaseHelper
import io.github.snaider777.memorama.data.ResultadoRegistro
import io.github.snaider777.memorama.databinding.ActivityRegistroBinding
import io.github.snaider777.memorama.util.Validaciones
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private lateinit var db: DatabaseHelper

    private val campos: List<TextInputLayout>
        get() = listOf(binding.tilNombre, binding.tilCorreo, binding.tilContrasena, binding.tilConfirmar)

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

        db = DatabaseHelper(this)
        if (intent.getBooleanExtra(Extras.PARA_JUGADOR_2, false)) {
            binding.txtTitulo.setText(R.string.registro_titulo_jugador2)
        }

        campos.forEach { it.limpiarErrorAlEscribir() }
        binding.etConfirmar.alPulsarListo { crearCuenta() }
        binding.btnCrearCuenta.setOnClickListener { crearCuenta() }
        binding.btnIrLogin.setOnClickListener { finish() }
    }

    private fun crearCuenta() {
        val nombre = binding.tilNombre.textoLimpio()
        val correo = binding.tilCorreo.textoLimpio()
        val contrasena = binding.tilContrasena.textoCrudo()
        if (!camposValidos(nombre, correo, contrasena, binding.tilConfirmar.textoCrudo())) return

        when (val resultado = db.registrarUsuario(nombre, correo, contrasena)) {
            is ResultadoRegistro.Exito -> devolverCorreo(resultado.usuario.correo)
            ResultadoRegistro.CorreoEnUso -> binding.tilCorreo.error = getString(R.string.error_correo_en_uso)
            ResultadoRegistro.NombreEnUso -> binding.tilNombre.error = getString(R.string.error_nombre_en_uso)
            ResultadoRegistro.Error -> Snackbar.make(binding.root, R.string.error_registro, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun camposValidos(nombre: String, correo: String, contrasena: String, confirmacion: String): Boolean {
        binding.tilNombre.error =
            if (Validaciones.usuarioValido(nombre)) null else getString(R.string.error_nombre_invalido)
        binding.tilCorreo.error = errorDeCorreo(correo)
        binding.tilContrasena.error = when {
            contrasena.isEmpty() -> getString(R.string.error_contrasena_vacia)
            !Validaciones.contrasenaValida(contrasena) -> getString(R.string.error_contrasena_corta)
            else -> null
        }
        binding.tilConfirmar.error =
            if (confirmacion == contrasena) null else getString(R.string.error_contrasenas_distintas)
        return campos.all { it.error == null }
    }

    private fun devolverCorreo(correo: String) {
        setResult(RESULT_OK, Intent().putExtra(Extras.CORREO_REGISTRADO, correo))
        finish()
    }
}
