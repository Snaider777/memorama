package com.example.juegomemoria.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import com.example.juegomemoria.R
import com.example.juegomemoria.data.DatabaseHelper
import com.example.juegomemoria.data.Usuario
import com.example.juegomemoria.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper
    private lateinit var registro: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

        db = DatabaseHelper(this)
        registro = lanzadorDeRegistro(binding.tilCorreo, binding.tilContrasena)

        binding.abanico.cargarCartas()
        binding.tilCorreo.limpiarErrorAlEscribir()
        binding.tilContrasena.limpiarErrorAlEscribir()
        binding.etContrasena.alPulsarListo { iniciarSesion() }
        binding.btnIniciarSesion.setOnClickListener { iniciarSesion() }
        binding.btnIrRegistro.setOnClickListener {
            registro.launch(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun iniciarSesion() {
        if (!validarAcceso(binding.tilCorreo, binding.tilContrasena)) return
        val usuario = db.autenticar(binding.tilCorreo.textoLimpio(), binding.tilContrasena.textoCrudo())
        if (usuario == null) {
            binding.tilContrasena.error = getString(R.string.error_credenciales)
            return
        }
        abrirMenu(usuario)
    }

    private fun abrirMenu(usuario: Usuario) {
        binding.btnIniciarSesion.isEnabled = false
        val intent = Intent(this, MainActivity::class.java)
            .ponerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE, Jugador(usuario.id, usuario.nombre))
            .putExtra(Extras.USUARIO_CORREO, usuario.correo)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
