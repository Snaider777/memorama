package com.example.juegomemoria.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.juegomemoria.data.DatabaseHelper
import com.example.juegomemoria.data.Usuario
import com.example.juegomemoria.databinding.ActivityRegistroBinding

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private lateinit var db: DatabaseHelper
    private var paraJugador2 = false
    private var jugador1 = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        paraJugador2 = intent.getBooleanExtra("paraJugador2", false)
        jugador1 = intent.getStringExtra("jugador1") ?: ""

        if (paraJugador2) {
            binding.txtTitulo.text = "Registro del Jugador 2"
        }

        binding.btnRegistro.setOnClickListener {
            val usuario = binding.etUsuarioRegistro.text.toString().trim()
            val correo = binding.etCorreoRegistro.text.toString().trim()
            val contrasena = binding.etContrasenaRegistro.text.toString().trim()

            if (usuario.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (paraJugador2 && usuario.equals(jugador1, ignoreCase = true)) {
                Toast.makeText(this, "El Jugador 2 no puede usar el mismo nombre que el Jugador 1", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (db.existeUsuario(usuario)) {
                Toast.makeText(this, "El usuario ya existe", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val resultado = db.insertarUsuario(Usuario(usuario = usuario, correo = correo, contrasena = contrasena))

            if (resultado > 0) {
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                if (paraJugador2) {
                    val resultadoIntent = Intent()
                    resultadoIntent.putExtra("usuario2", usuario)
                    setResult(Activity.RESULT_OK, resultadoIntent)
                    finish()
                } else {
                    finish()
                }
            } else {
                Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show()
            }
        }

        binding.txtIrLogin.setOnClickListener {
            finish()
        }
    }
}
