package com.example.juegomemoria.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.juegomemoria.R
import com.example.juegomemoria.data.Carta
import com.example.juegomemoria.data.DatabaseHelper
import com.example.juegomemoria.data.Record
import com.example.juegomemoria.data.RepositorioImagenes
import com.example.juegomemoria.databinding.ActivityTableroBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt
import kotlin.random.Random

class TableroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTableroBinding
    private lateinit var db: DatabaseHelper
    private val handler = Handler(Looper.getMainLooper())

    private var usuario = ""
    private var jugador2 = ""
    private var parejas = 4
    private var modoDosJugadores = false

    private var rondaActual = 1
    private var puntajeP1 = 0
    private var puntajeP2 = 0
    private var parejasRondaP1 = 0
    private var parejasRondaP2 = 0
    private var turnoActual = 0
    private var turnoDelIntento = 0

    private val cartas = mutableListOf<Carta>()
    private val seleccionadas = mutableListOf<Int>()
    private val vistas = mutableListOf<Pair<ImageView, TextView>>()
    private var bloqueado = true
    private var encontradas = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTableroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        usuario = intent.getStringExtra("usuario") ?: ""
        jugador2 = intent.getStringExtra("jugador2") ?: ""
        modoDosJugadores = jugador2.isNotEmpty()

        if (modoDosJugadores) {
            parejas = PAREJAS_POR_RONDA[0]
            binding.cronometro.visibility = View.GONE
            sortearTurno()
        } else {
            parejas = intent.getIntExtra("parejas", 4)
            binding.cronometro.text = "Tiempo: 00:00"
            binding.cronometro.visibility = View.VISIBLE
        }

        binding.txtEncabezado.text = encabezado()
        binding.txtEstado.text = estadoJuego()
        binding.btnVolver.setOnClickListener { finish() }

        cargarTablero()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }

    private fun encabezado(): String =
        if (modoDosJugadores)
            "Ronda $rondaActual de ${PAREJAS_POR_RONDA.size}  •  ${PAREJAS_POR_RONDA[rondaActual - 1]} parejas\nJugador 1: $usuario   vs   Jugador 2: $jugador2"
        else
            "Jugador: $usuario\nParejas: $parejas"

    private fun sortearTurno() {
        turnoActual = if (Random.nextBoolean()) 1 else 2
    }

    private fun nombreTurno(): String = if (turnoActual == 1) usuario else jugador2

    private fun cargarTablero() {
        bloqueado = true
        binding.pbCargando.visibility = View.VISIBLE
        binding.txtCargando.visibility = View.VISIBLE

        val pagina = Random.nextInt(1, 13)

        RepositorioImagenes.obtenerUrls(parejas, pagina) { urls, error ->
            runOnUiThread {
                binding.pbCargando.visibility = View.INVISIBLE
                binding.txtCargando.visibility = View.INVISIBLE
                if (urls != null) {
                    prepararCartas(urls)
                    construirTablero()
                } else {
                    dialogoError(error ?: "Error desconocido")
                }
            }
        }
    }

    private fun dialogoError(mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle("Sin conexión")
            .setMessage("$mensaje\n\nVerifica tu conexión a internet e intenta de nuevo.")
            .setPositiveButton("Reintentar") { _, _ -> cargarTablero() }
            .setNegativeButton("Volver") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun prepararCartas(urls: List<String>) {
        cartas.clear()
        encontradas = 0
        seleccionadas.clear()
        val unidades = urls.flatMapIndexed { indice, url ->
            listOf(Carta(par = indice, url = url), Carta(par = indice, url = url))
        }
        cartas.addAll(unidades.shuffled())
    }

    private fun construirTablero() {
        vistas.clear()
        binding.glTablero.removeAllViews()

        val columnas = ceil(sqrt(cartas.size.toDouble())).toInt()
        binding.glTablero.columnCount = columnas

        val metricas = resources.displayMetrics
        val gap = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8f, metricas).toInt()
        val disponibles = metricas.widthPixels - binding.glTablero.paddingStart - binding.glTablero.paddingEnd
        val lado = floor((disponibles - gap * (columnas + 1)) / columnas.toDouble()).toInt()

        cartas.forEachIndexed { indice, _ ->
            val tarjeta = FrameLayout(this)

            val paramsTarjeta = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            )
            paramsTarjeta.width = lado
            paramsTarjeta.height = lado
            paramsTarjeta.setMargins(gap / 2, gap / 2, gap / 2, gap / 2)
            tarjeta.layoutParams = paramsTarjeta
            tarjeta.setBackgroundResource(R.drawable.fondo_carta)
            tarjeta.setOnClickListener { voltearCarta(indice) }

            val imagen = ImageView(this)
            imagen.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            imagen.scaleType = ImageView.ScaleType.CENTER_CROP

            val tapa = TextView(this)
            tapa.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            tapa.text = "?"
            tapa.textSize = 24f
            tapa.setTextColor(ContextCompat.getColor(this, android.R.color.white))

            tarjeta.addView(imagen)
            tarjeta.addView(tapa)
            vistas.add(imagen to tapa)
            binding.glTablero.addView(tarjeta)
        }

        if (!modoDosJugadores) {
            binding.cronometro.stop()
            binding.cronometro.base = SystemClock.elapsedRealtime()
            binding.cronometro.start()
        }

        bloqueado = false
        actualizarEstado()
    }

    private fun voltearCarta(indice: Int) {
        if (bloqueado) return
        val carta = cartas[indice]
        if (carta.volteada || carta.emparejada) return

        if (seleccionadas.isEmpty() && modoDosJugadores) {
            turnoDelIntento = turnoActual
        }

        carta.volteada = true
        seleccionadas.add(indice)
        mostrarCara(indice)

        if (seleccionadas.size == 2) {
            bloqueado = true
            handler.postDelayed({ comprobarPareja() }, 650)
        }
    }

    private fun mostrarCara(indice: Int) {
        val (imagen, tapa) = vistas[indice]
        tapa.visibility = View.GONE
        Glide.with(this)
            .load(cartas[indice].url)
            .centerCrop()
            .into(imagen)
    }

    private fun taparCarta(indice: Int) {
        val (imagen, tapa) = vistas[indice]
        tapa.visibility = View.VISIBLE
        imagen.setImageResource(0)
    }

    private fun comprobarPareja() {
        val primera = seleccionadas[0]
        val segunda = seleccionadas[1]

        if (cartas[primera].par == cartas[segunda].par) {
            cartas[primera].emparejada = true
            cartas[segunda].emparejada = true
            encontradas++

            if (modoDosJugadores) {
                if (turnoDelIntento == 1) {
                    puntajeP1++
                    parejasRondaP1++
                } else {
                    puntajeP2++
                    parejasRondaP2++
                }
            }

            seleccionadas.clear()
            bloqueado = false
            actualizarEstado()

            if (encontradas == parejas) {
                if (modoDosJugadores && rondaActual < PAREJAS_POR_RONDA.size) {
                    handler.postDelayed({ dialogoFinDeRonda() }, 400)
                } else if (modoDosJugadores) {
                    handler.postDelayed({ dialogoFinal() }, 400)
                } else {
                    handler.postDelayed({ mostrarVictoria() }, 400)
                }
            }
        } else {
            cartas[primera].volteada = false
            cartas[segunda].volteada = false
            taparCarta(primera)
            taparCarta(segunda)
            seleccionadas.clear()

            if (modoDosJugadores) {
                turnoActual = if (turnoActual == 1) 2 else 1
            }

            bloqueado = false
            actualizarEstado()
        }
    }

    private fun actualizarEstado() {
        binding.txtEstado.text = estadoJuego()
    }

    private fun estadoJuego(): String =
        if (modoDosJugadores)
            "Turno de: ${nombreTurno()}  •  Parejas de la ronda: $encontradas/$parejas\nP1 ($usuario): $puntajeP1   |   P2 ($jugador2): $puntajeP2"
        else
            "Parejas: $encontradas/$parejas"

    private fun dialogoFinDeRonda() {
        val mensaje = "Parejas de la ronda $rondaActual:\nP1 ($usuario): $parejasRondaP1\nP2 ($jugador2): $parejasRondaP2\n\nMarcador acumulado:\nP1: $puntajeP1   |   P2: $puntajeP2\n\nLa siguiente ronda tendrá ${PAREJAS_POR_RONDA[rondaActual]} parejas y el turno inicial se sorteará de nuevo."

        AlertDialog.Builder(this)
            .setTitle("Fin de la ronda $rondaActual")
            .setMessage(mensaje)
            .setPositiveButton("Jugar ronda ${rondaActual + 1}") { _, _ ->
                rondaActual++
                iniciarNuevaRonda()
            }
            .setNegativeButton("Abandonar partida") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun iniciarNuevaRonda() {
        parejas = PAREJAS_POR_RONDA[rondaActual - 1]
        parejasRondaP1 = 0
        parejasRondaP2 = 0
        sortearTurno()
        binding.txtEncabezado.text = encabezado()
        actualizarEstado()
        cargarTablero()
    }

    private fun dialogoFinal() {
        val mensaje = when {
            puntajeP1 > puntajeP2 -> "¡Ganó $usuario (P1)!\nP1: $puntajeP1 parejas   |   P2: $puntajeP2 parejas"
            puntajeP2 > puntajeP1 -> "¡Ganó $jugador2 (P2)!\nP1: $puntajeP1 parejas   |   P2: $puntajeP2 parejas"
            else -> "¡Empate!\nP1 ($usuario): $puntajeP1 parejas   |   P2 ($jugador2): $puntajeP2 parejas"
        }

        AlertDialog.Builder(this)
            .setTitle("Partida finalizada — Rondas completadas: ${PAREJAS_POR_RONDA.size}")
            .setMessage(mensaje)
            .setPositiveButton("Volver al menú") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun formatearTiempo(segundos: Long): String {
        val minutos = segundos / 60
        val resto = segundos % 60
        return String.format(Locale.US, "%02d:%02d", minutos, resto)
    }

    private fun mostrarVictoria() {
        binding.cronometro.stop()
        val segundos = (SystemClock.elapsedRealtime() - binding.cronometro.base) / 1000
        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val resultado = db.insertarRecord(
            Record(
                usuario = usuario,
                tiempo = segundos.toInt(),
                modo = "unJugador",
                fecha = fecha
            )
        )
        val mensaje = if (resultado > 0) {
            "¡Resolviste el memorama, $usuario!\nTiempo final: ${formatearTiempo(segundos)}\nTu récord fue guardado en la tabla de posiciones."
        } else {
            "¡Resolviste el memorama, $usuario!\nTiempo final: ${formatearTiempo(segundos)}\nNo se pudo guardar el récord."
        }

        AlertDialog.Builder(this)
            .setTitle("Partida completada")
            .setMessage(mensaje)
            .setPositiveButton("Volver al menú") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    companion object {
        private val PAREJAS_POR_RONDA = intArrayOf(3, 4, 5, 6, 7, 9, 11)
    }
}
