package io.github.snaider777.memorama.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.DatabaseHelper
import io.github.snaider777.memorama.databinding.ActivityLeaderboardBinding
import io.github.snaider777.memorama.juego.Dificultad

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLeaderboardBinding
    private lateinit var db: DatabaseHelper
    private val adaptador = RankingAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

        db = DatabaseHelper(this)
        binding.listaRanking.layoutManager = LinearLayoutManager(this)
        binding.listaRanking.adapter = adaptador
        binding.btnAtras.setOnClickListener { finish() }
        binding.grupoDificultad.addOnButtonCheckedListener { _, idBoton, marcado ->
            if (marcado) mostrarRanking(dificultadDeBoton(idBoton))
        }

        val inicial = Dificultad.desdeParejas(intent.getIntExtra(Extras.PAREJAS, Dificultad.FACIL.parejas))
        binding.grupoDificultad.check(botonDeDificultad(inicial))
    }

    private fun mostrarRanking(dificultad: Dificultad) {
        val posiciones = db.obtenerRanking(dificultad.parejas)
        binding.txtDetalle.text = getString(R.string.ranking_detalle, dificultad.parejas)
        adaptador.submitList(posiciones)
        binding.vacio.isVisible = posiciones.isEmpty()
        binding.listaRanking.isVisible = posiciones.isNotEmpty()
    }

    private fun dificultadDeBoton(idBoton: Int): Dificultad = when (idBoton) {
        R.id.btnMedio -> Dificultad.MEDIO
        R.id.btnDificil -> Dificultad.DIFICIL
        else -> Dificultad.FACIL
    }

    private fun botonDeDificultad(dificultad: Dificultad): Int = when (dificultad) {
        Dificultad.FACIL -> R.id.btnFacil
        Dificultad.MEDIO -> R.id.btnMedio
        Dificultad.DIFICIL -> R.id.btnDificil
    }
}
