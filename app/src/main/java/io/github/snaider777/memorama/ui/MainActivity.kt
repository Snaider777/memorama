package io.github.snaider777.memorama.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.DatabaseHelper
import io.github.snaider777.memorama.data.SesionGuardada
import io.github.snaider777.memorama.databinding.ActivityMainBinding
import io.github.snaider777.memorama.databinding.HojaDificultadBinding
import io.github.snaider777.memorama.databinding.ItemDificultadBinding
import io.github.snaider777.memorama.juego.Dificultad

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
        val hoja = BottomSheetDialog(this)
        val contenido = HojaDificultadBinding.inflate(layoutInflater)
        val db = DatabaseHelper(this)
        Dificultad.entries.forEach { dificultad ->
            val opcion = ItemDificultadBinding.inflate(layoutInflater, contenido.listaDificultades, true)
            opcion.txtParejas.text = dificultad.parejas.toString()
            opcion.txtNombre.text = getString(R.string.dificultad_opcion, nombreDificultad(dificultad), dificultad.parejas)
            opcion.txtMejorMarca.text = db.mejorMarca(jugador.id, dificultad.parejas)
                ?.let { getString(R.string.dificultad_mejor_marca, formatearTiempo(it.tiempoSegundos.toLong()), it.movimientos) }
                ?: getString(R.string.dificultad_sin_marca)
            opcion.root.setOnClickListener {
                hoja.dismiss()
                iniciarUnJugador(dificultad)
            }
        }
        hoja.setContentView(contenido.root)
        hoja.show()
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
            .setPositiveButton(R.string.btn_cerrar_sesion) { _, _ ->
                SesionGuardada(this).cerrar()
                irAlLogin()
            }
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
