package com.example.juegomemoria.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.juegomemoria.R
import com.example.juegomemoria.databinding.ActivityMainBinding
import com.example.juegomemoria.juego.Dificultad
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var jugador: Jugador

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

        jugador = intent.leerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE) ?: run {
            irAlLogin()
            return
        }

        binding.txtSaludo.text = getString(R.string.menu_saludo, jugador.nombre)
        binding.txtCorreo.text = intent.getStringExtra(Extras.USUARIO_CORREO).orEmpty()
        binding.abanico.cargarCartas()

        binding.tarjetaUnJugador.setOnClickListener { elegirDificultad() }
        binding.tarjetaDosJugadores.setOnClickListener { abrirModoDosJugadores() }
        binding.tarjetaRanking.setOnClickListener {
            startActivity(Intent(this, LeaderboardActivity::class.java))
        }
        binding.btnCerrarSesion.setOnClickListener { confirmarCierreDeSesion() }
    }

    private fun elegirDificultad() {
        val dificultades = Dificultad.entries
        val opciones = dificultades
            .map { getString(R.string.dificultad_opcion, nombreDificultad(it), it.parejas) }
            .toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialogo_dificultad_titulo)
            .setItems(opciones) { _, indice -> iniciarUnJugador(dificultades[indice]) }
            .setNegativeButton(R.string.btn_cancelar, null)
            .show()
    }

    private fun iniciarUnJugador(dificultad: Dificultad) {
        val intent = Intent(this, TableroActivity::class.java)
            .ponerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE, jugador)
            .putExtra(Extras.PAREJAS, dificultad.parejas)
        startActivity(intent)
    }

    private fun abrirModoDosJugadores() {
        val intent = Intent(this, LoginJugador2Activity::class.java)
            .ponerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE, jugador)
        startActivity(intent)
    }

    private fun confirmarCierreDeSesion() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialogo_cerrar_sesion_titulo)
            .setMessage(R.string.dialogo_cerrar_sesion_mensaje)
            .setPositiveButton(R.string.btn_cerrar_sesion) { _, _ -> irAlLogin() }
            .setNegativeButton(R.string.btn_cancelar, null)
            .show()
    }

    private fun irAlLogin() {
        val intent = Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
