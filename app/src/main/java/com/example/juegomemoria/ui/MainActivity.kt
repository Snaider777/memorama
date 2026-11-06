package com.example.juegomemoria.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.juegomemoria.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val usuario = intent.getStringExtra("usuario") ?: ""
        binding.txtUsuario.text = "Usuario: $usuario"

        binding.btnUnJugador.setOnClickListener {
            val intent = Intent(this, TableroActivity::class.java)
            intent.putExtra("usuario", usuario)
            intent.putExtra("parejas", 4)
            startActivity(intent)
        }

        binding.btnDosJugadores.setOnClickListener {
            val intent = Intent(this, LoginJugador2Activity::class.java)
            intent.putExtra("jugador1", usuario)
            startActivity(intent)
        }

        binding.btnLeaderboard.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
        }
    }
}
