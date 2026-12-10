package io.github.snaider777.memorama.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.DatabaseHelper
import io.github.snaider777.memorama.data.SesionGuardada
import io.github.snaider777.memorama.data.Usuario
import io.github.snaider777.memorama.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: DatabaseHelper
    private lateinit var sesion: SesionGuardada
    private lateinit var registro: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        db = DatabaseHelper(this)
        sesion = SesionGuardada(this)
        restaurarSesion()?.let {
            abrirMenu(it)
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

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

    private fun restaurarSesion(): Usuario? {
        val id = sesion.usuarioId() ?: return null
        return db.buscarUsuario(id) ?: run {
            sesion.cerrar()
            null
        }
    }

    private fun iniciarSesion() {
        if (!validarAcceso(binding.tilCorreo, binding.tilContrasena)) return
        val usuario = db.autenticar(binding.tilCorreo.textoLimpio(), binding.tilContrasena.textoCrudo())
        if (usuario == null) {
            binding.tilContrasena.error = getString(R.string.error_credenciales)
            return
        }
        sesion.guardar(usuario)
        binding.btnIniciarSesion.isEnabled = false
        abrirMenu(usuario)
    }

    private fun abrirMenu(usuario: Usuario) {
        val intent = Intent(this, MainActivity::class.java)
            .ponerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE, Jugador(usuario.id, usuario.nombre))
            .putExtra(Extras.USUARIO_CORREO, usuario.correo)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
