package com.example.juegomemoria.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.juegomemoria.data.DatabaseHelper
import com.example.juegomemoria.databinding.ActivityLeaderboardBinding

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLeaderboardBinding
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        val records = db.obtenerLeaderboard()

        val lineas = records.mapIndexed { index, r ->
            val segundos = r.tiempo.toLong()
            val tiempoTexto = if (segundos >= 60) {
                String.format(
                    java.util.Locale.US,
                    "%02d:%02d",
                    segundos / 60,
                    segundos % 60
                )
            } else {
                "${segundos}s"
            }
            val modoTexto = if (r.modo == "unJugador") "1 Jugador" else "2 Jugadores"
            "${index + 1}. ${r.usuario}  -  $tiempoTexto  -  $modoTexto  -  ${r.fecha}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            lineas.toTypedArray()
        )
        binding.lvLeaderboard.adapter = adapter

        if (lineas.isEmpty()) {
            binding.lvLeaderboard.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                arrayOf("Aún no hay récords guardados. Juega una partida de 1 Jugador para crear el primero.")
            )
        }

        binding.btnVolver.setOnClickListener {
            finish()
        }
    }
}
