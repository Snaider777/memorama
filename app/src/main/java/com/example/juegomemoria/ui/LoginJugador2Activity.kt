package com.example.juegomemoria.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.juegomemoria.data.DatabaseHelper
import com.example.juegomemoria.databinding.ActivityLoginJugador2Binding

class LoginJugador2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginJugador2Binding
    private lateinit var db: DatabaseHelper
    private var jugador1: String = ""

    private val registrarJugador2 = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == RESULT_OK) {
            val nombre = resultado.data?.getStringExtra("usuario2") ?: ""
            binding.etUsuarioJugador2.setText(nombre)
            binding.etContrasenaJugador2.text?.clear()
            Toast.makeText(this, "Cuenta creada. Ingresa la contraseña para jugar.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginJugador2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        jugador1 = intent.getStringExtra("jugador1") ?: ""

        binding.txtJugador1.text = "Jugador 1: $jugador1"

        binding.btnLoginJugador2.setOnClickListener {
            val usuario = binding.etUsuarioJugador2.text.toString().trim()
            val contrasena = binding.etContrasenaJugador2.text.toString().trim()

            if (usuario.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (usuario.equals(jugador1, ignoreCase = true)) {
                Toast.makeText(this, "El Jugador 2 no puede ser el mismo que el Jugador 1", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!db.existeUsuario(usuario)) {
                val intent = Intent(this, RegistroActivity::class.java)
                intent.putExtra("paraJugador2", true)
                intent.putExtra("jugador1", jugador1)
                registrarJugador2.launch(intent)
                return@setOnClickListener
            }

            if (!db.validarCredenciales(usuario, contrasena)) {
                Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, TableroActivity::class.java)
            intent.putExtra("usuario", jugador1)
            intent.putExtra("jugador2", usuario)
            intent.putExtra("parejas", 4)
            startActivity(intent)
            finish()
        }

        binding.txtCancelar.setOnClickListener {
            finish()
        }
    }
}
