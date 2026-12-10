package io.github.snaider777.memorama.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.DatabaseHelper
import io.github.snaider777.memorama.databinding.ActivityLoginJugador2Binding

class LoginJugador2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginJugador2Binding
    private lateinit var db: DatabaseHelper
    private lateinit var jugador1: Jugador
    private lateinit var registro: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        binding = ActivityLoginJugador2Binding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

        jugador1 = intent.leerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE) ?: run {
            finish()
            return
        }
        db = DatabaseHelper(this)
        registro = lanzadorDeRegistro(binding.tilCorreo, binding.tilContrasena)

        binding.txtJugador1.text = jugador1.nombre
        binding.tilCorreo.limpiarErrorAlEscribir()
        binding.tilContrasena.limpiarErrorAlEscribir()
        binding.etContrasena.alPulsarListo { comenzarPartida() }
        binding.btnAtras.setOnClickListener { finish() }
        binding.btnComenzar.setOnClickListener { comenzarPartida() }
        binding.btnCrearCuenta.setOnClickListener {
            registro.launch(Intent(this, RegistroActivity::class.java).putExtra(Extras.PARA_JUGADOR_2, true))
        }
    }

    private fun comenzarPartida() {
        if (!validarAcceso(binding.tilCorreo, binding.tilContrasena)) return
        val jugador2 = db.autenticar(binding.tilCorreo.textoLimpio(), binding.tilContrasena.textoCrudo())
        when {
            jugador2 == null -> binding.tilContrasena.error = getString(R.string.error_credenciales)
            jugador2.id == jugador1.id -> binding.tilCorreo.error = getString(R.string.error_mismo_jugador)
            else -> iniciarTablero(Jugador(jugador2.id, jugador2.nombre))
        }
    }

    private fun iniciarTablero(jugador2: Jugador) {
        binding.btnComenzar.isEnabled = false
        val intent = Intent(this, TableroActivity::class.java)
            .ponerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE, jugador1)
            .ponerJugador(Extras.RIVAL_ID, Extras.RIVAL_NOMBRE, jugador2)
        startActivity(intent)
        finish()
    }
}
