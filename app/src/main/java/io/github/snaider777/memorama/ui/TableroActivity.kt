package io.github.snaider777.memorama.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.GridLayout
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnLayout
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.DatabaseHelper
import io.github.snaider777.memorama.data.RecordPartida
import io.github.snaider777.memorama.data.RepositorioCartas
import io.github.snaider777.memorama.databinding.ActivityTableroBinding
import io.github.snaider777.memorama.databinding.ItemCartaBinding
import io.github.snaider777.memorama.juego.CalculadoraTablero
import io.github.snaider777.memorama.juego.Dificultad
import io.github.snaider777.memorama.juego.PartidaMemoria
import io.github.snaider777.memorama.juego.ReglasJuego
import io.github.snaider777.memorama.juego.ResultadoComparacion
import io.github.snaider777.memorama.juego.ResultadoVolteo
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class TableroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTableroBinding
    private lateinit var db: DatabaseHelper
    private lateinit var repositorio: RepositorioCartas
    private lateinit var jugadores: List<Jugador>

    private val manejador = Handler(Looper.getMainLooper())
    private val vistas = mutableListOf<ItemCartaBinding>()

    private var dificultad = Dificultad.FACIL
    private var ronda = 1
    private var marcadorTotal = listOf(0, 0)
    private var partida: PartidaMemoria? = null
    private var bloqueado = true
    private var cronometroActivo = false
    private var pausadoEn = 0L
    private var dialogoSalida: AlertDialog? = null

    private val modoDosJugadores: Boolean get() = jugadores.size == 2

    override fun onCreate(savedInstanceState: Bundle?) {
        activarBordeABorde()
        super.onCreate(savedInstanceState)
        binding = ActivityTableroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.aplicarMargenesDeSistema()

        jugadores = leerJugadores() ?: run {
            finish()
            return
        }
        db = DatabaseHelper(this)
        repositorio = RepositorioCartas.crear(this)
        dificultad = Dificultad.desdeParejas(intent.getIntExtra(Extras.PAREJAS, Dificultad.FACIL.parejas))

        binding.panelUnJugador.isVisible = !modoDosJugadores
        binding.panelDosJugadores.isVisible = modoDosJugadores
        binding.btnSalir.setOnClickListener { confirmarSalida() }
        onBackPressedDispatcher.addCallback(this) { confirmarSalida() }
        binding.contenedorTablero.doOnLayout { cargarRonda() }
    }

    override fun onStart() {
        super.onStart()
        if (cronometroActivo && pausadoEn > 0) {
            binding.cronometro.base += SystemClock.elapsedRealtime() - pausadoEn
            pausadoEn = 0
            binding.cronometro.start()
        }
    }

    override fun onStop() {
        super.onStop()
        if (cronometroActivo) {
            pausadoEn = SystemClock.elapsedRealtime()
            binding.cronometro.stop()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        manejador.removeCallbacksAndMessages(null)
    }

    private fun leerJugadores(): List<Jugador>? {
        val jugador1 = intent.leerJugador(Extras.USUARIO_ID, Extras.USUARIO_NOMBRE) ?: return null
        val jugador2 = intent.leerJugador(Extras.RIVAL_ID, Extras.RIVAL_NOMBRE)
        return listOfNotNull(jugador1, jugador2)
    }

    private fun parejasActuales(): Int =
        if (modoDosJugadores) ReglasJuego.parejasDeRonda(ronda) else dificultad.parejas

    private fun cargarRonda() {
        bloqueado = true
        partida = null
        vistas.clear()
        binding.glTablero.removeAllViews()
        binding.cargando.isVisible = true
        prepararEncabezado()
        repositorio.obtenerImagenes(parejasActuales()) { resultado ->
            if (isFinishing || isDestroyed) return@obtenerImagenes
            binding.cargando.isVisible = false
            resultado.onSuccess(::iniciarPartida).onFailure(::mostrarErrorDeCarga)
        }
    }

    private fun prepararEncabezado() {
        if (modoDosJugadores) {
            binding.txtTitulo.text = getString(R.string.tablero_titulo_dos_jugadores, ronda, ReglasJuego.TOTAL_RONDAS)
            binding.txtSubtitulo.text = getString(R.string.tablero_subtitulo_dos_jugadores, parejasActuales())
            binding.txtNombreJugador1.text = jugadores[0].nombre
            binding.txtNombreJugador2.text = jugadores[1].nombre
        } else {
            binding.txtTitulo.text = getString(R.string.tablero_titulo_un_jugador, nombreDificultad(dificultad))
            binding.txtSubtitulo.text =
                getString(R.string.tablero_subtitulo_un_jugador, jugadores[0].nombre, dificultad.parejas)
            detenerCronometro()
            binding.cronometro.base = SystemClock.elapsedRealtime()
        }
    }

    private fun detenerCronometro() {
        cronometroActivo = false
        pausadoEn = 0
        binding.cronometro.stop()
    }

    private fun iniciarPartida(imagenes: List<String>) {
        val jugadorInicial = if (modoDosJugadores) Random.nextInt(jugadores.size) else 0
        val nueva = PartidaMemoria(imagenes, jugadores.size, jugadorInicial)
        partida = nueva
        construirTablero(nueva)
        actualizarMarcador(nueva)
        if (modoDosJugadores) {
            mostrarEstado(getString(R.string.estado_sorteo, jugadores[jugadorInicial].nombre))
        } else {
            mostrarEstado(getString(R.string.estado_un_jugador))
            binding.cronometro.base = SystemClock.elapsedRealtime()
            binding.cronometro.start()
            cronometroActivo = true
        }
        bloqueado = false
    }

    private fun construirTablero(actual: PartidaMemoria) {
        val separacion = resources.getDimensionPixelSize(R.dimen.separacion_cartas)
        val disposicion = CalculadoraTablero.calcular(
            totalCartas = actual.cartas.size,
            anchoDisponible = binding.contenedorTablero.width,
            altoDisponible = binding.contenedorTablero.height,
            separacion = separacion,
            anchoMaximo = resources.getDimensionPixelSize(R.dimen.ancho_maximo_carta)
        )
        binding.glTablero.columnCount = disposicion.columnas
        actual.cartas.forEachIndexed { indice, carta ->
            val vista = ItemCartaBinding.inflate(layoutInflater, binding.glTablero, false)
            vista.root.layoutParams = GridLayout.LayoutParams().apply {
                width = disposicion.anchoCarta
                height = disposicion.altoCarta
                setMargins(separacion / 2, separacion / 2, separacion / 2, separacion / 2)
            }
            Glide.with(this)
                .load(carta.imagen)
                .override(disposicion.anchoCarta, disposicion.altoCarta)
                .centerCrop()
                .into(vista.imgCara)
            vista.root.setOnClickListener { alPulsarCarta(indice) }
            vistas.add(vista)
            binding.glTablero.addView(vista.root)
            AnimacionesCarta.entrada(vista.root, indice)
        }
    }

    private fun alPulsarCarta(indice: Int) {
        val actual = partida ?: return
        if (bloqueado) return
        when (actual.voltear(indice)) {
            ResultadoVolteo.Ignorado -> Unit
            is ResultadoVolteo.PrimeraCarta -> descubrir(indice)
            is ResultadoVolteo.SegundaCarta -> {
                bloqueado = true
                descubrir(indice)
                manejador.postDelayed({ resolverJugada(actual) }, RETRASO_COMPARACION_MS)
            }
        }
    }

    private fun descubrir(indice: Int) {
        vistas[indice].root.contentDescription = getString(R.string.carta_visible)
        AnimacionesCarta.voltear(vistas[indice], mostrarCara = true)
    }

    private fun resolverJugada(actual: PartidaMemoria) {
        when (val resultado = actual.resolver()) {
            is ResultadoComparacion.Pareja -> alEncontrarPareja(actual, resultado)
            is ResultadoComparacion.Fallo -> alFallar(actual, resultado)
        }
    }

    private fun alEncontrarPareja(actual: PartidaMemoria, pareja: ResultadoComparacion.Pareja) {
        listOf(pareja.primera, pareja.segunda).forEach { indice ->
            vistas[indice].root.contentDescription = getString(R.string.carta_emparejada)
            AnimacionesCarta.celebrarPareja(vistas[indice].root)
        }
        actualizarMarcador(actual)
        mostrarEstado(
            if (modoDosJugadores) getString(R.string.estado_pareja_sigue, jugadores[pareja.jugador].nombre)
            else getString(R.string.estado_pareja)
        )
        if (pareja.tableroCompleto) {
            manejador.postDelayed({ alCompletarTablero(actual) }, RETRASO_FIN_MS)
        } else {
            bloqueado = false
        }
    }

    private fun alFallar(actual: PartidaMemoria, fallo: ResultadoComparacion.Fallo) {
        listOf(fallo.primera, fallo.segunda).forEach { indice ->
            vistas[indice].root.contentDescription = getString(R.string.carta_oculta)
        }
        AnimacionesCarta.voltear(vistas[fallo.primera], mostrarCara = false)
        AnimacionesCarta.voltear(vistas[fallo.segunda], mostrarCara = false) { bloqueado = false }
        actualizarMarcador(actual)
        mostrarEstado(
            if (modoDosJugadores) getString(R.string.estado_fallo, jugadores[fallo.siguienteTurno].nombre)
            else getString(R.string.estado_fallo_un_jugador)
        )
    }

    private fun actualizarMarcador(actual: PartidaMemoria) {
        if (!modoDosJugadores) {
            binding.txtMovimientos.text = actual.movimientos.toString()
            binding.txtParejas.text = getString(R.string.valor_parejas, actual.parejasEncontradas, actual.totalParejas)
            return
        }
        val totales = ReglasJuego.sumarMarcadores(marcadorTotal, actual.parejasPorJugador)
        binding.txtPuntosJugador1.text = totales[0].toString()
        binding.txtPuntosJugador2.text = totales[1].toString()
        AnimacionesCarta.marcarTurno(binding.tarjetaJugador1, activa = actual.turno == 0)
        AnimacionesCarta.marcarTurno(binding.tarjetaJugador2, activa = actual.turno == 1)
        binding.txtTurnoJugador1.isInvisible = actual.turno != 0
        binding.txtTurnoJugador2.isInvisible = actual.turno != 1
    }

    private fun mostrarEstado(texto: String) = AnimacionesCarta.cambiarTexto(binding.txtEstado, texto)

    private fun alCompletarTablero(actual: PartidaMemoria) {
        dialogoSalida?.dismiss()
        if (!modoDosJugadores) {
            detenerCronometro()
            registrarVictoria(actual)
            return
        }
        marcadorTotal = ReglasJuego.sumarMarcadores(marcadorTotal, actual.parejasPorJugador)
        if (ronda < ReglasJuego.TOTAL_RONDAS) dialogoFinDeRonda(actual) else dialogoFinal()
    }

    private fun registrarVictoria(actual: PartidaMemoria) {
        val segundos = ((SystemClock.elapsedRealtime() - binding.cronometro.base) / MILIS_POR_SEGUNDO).toInt()
        val fecha = SimpleDateFormat(FORMATO_FECHA, Locale.getDefault()).format(Date())
        val record = RecordPartida(jugadores[0].id, segundos, actual.movimientos, dificultad.parejas, fecha)
        val tiempo = formatearTiempo(segundos.toLong())
        val nivel = nombreDificultad(dificultad)
        val mensaje = if (db.insertarRecord(record) > 0) {
            val puesto = db.posicionEnRanking(record)
            if (puesto == 1) getString(R.string.dialogo_victoria_record, nivel, tiempo, actual.movimientos)
            else getString(R.string.dialogo_victoria_mensaje, tiempo, actual.movimientos, nivel, puesto)
        } else {
            getString(R.string.dialogo_victoria_error, tiempo, actual.movimientos)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialogo_victoria_titulo)
            .setMessage(mensaje)
            .setCancelable(false)
            .setPositiveButton(R.string.btn_jugar_otra) { _, _ -> cargarRonda() }
            .setNeutralButton(R.string.btn_ver_tabla) { _, _ -> abrirRanking() }
            .setNegativeButton(R.string.btn_volver_menu) { _, _ -> finish() }
            .show()
    }

    private fun abrirRanking() {
        startActivity(Intent(this, LeaderboardActivity::class.java).putExtra(Extras.PAREJAS, dificultad.parejas))
        finish()
    }

    private fun dialogoFinDeRonda(actual: PartidaMemoria) {
        val (jugador1, jugador2) = jugadores
        val mensaje = getString(
            R.string.dialogo_ronda_mensaje,
            jugador1.nombre, actual.parejasPorJugador[0],
            jugador2.nombre, actual.parejasPorJugador[1],
            marcadorTotal[0], marcadorTotal[1],
            ReglasJuego.parejasDeRonda(ronda + 1)
        )
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialogo_ronda_titulo, ronda))
            .setMessage(mensaje)
            .setCancelable(false)
            .setPositiveButton(getString(R.string.btn_siguiente_ronda, ronda + 1)) { _, _ ->
                ronda++
                cargarRonda()
            }
            .setNegativeButton(R.string.btn_abandonar) { _, _ -> finish() }
            .show()
    }

    private fun dialogoFinal() {
        val (jugador1, jugador2) = jugadores
        val titulo = ReglasJuego.ganador(marcadorTotal)
            ?.let { getString(R.string.dialogo_final_titulo, jugadores[it].nombre) }
            ?: getString(R.string.dialogo_final_empate)
        val mensaje = getString(
            R.string.dialogo_final_mensaje,
            ReglasJuego.TOTAL_RONDAS,
            jugador1.nombre, marcadorTotal[0],
            jugador2.nombre, marcadorTotal[1]
        )
        MaterialAlertDialogBuilder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setCancelable(false)
            .setPositiveButton(R.string.btn_revancha) { _, _ -> reiniciarTorneo() }
            .setNegativeButton(R.string.btn_volver_menu) { _, _ -> finish() }
            .show()
    }

    private fun reiniciarTorneo() {
        ronda = 1
        marcadorTotal = listOf(0, 0)
        cargarRonda()
    }

    private fun mostrarErrorDeCarga(error: Throwable) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialogo_error_titulo)
            .setMessage(error.message ?: getString(R.string.error_desconocido))
            .setCancelable(false)
            .setPositiveButton(R.string.btn_reintentar) { _, _ -> cargarRonda() }
            .setNegativeButton(R.string.btn_volver) { _, _ -> finish() }
            .show()
    }

    private fun confirmarSalida() {
        if (dialogoSalida?.isShowing == true) return
        dialogoSalida = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialogo_salir_titulo)
            .setMessage(R.string.dialogo_salir_mensaje)
            .setPositiveButton(R.string.btn_abandonar) { _, _ -> finish() }
            .setNegativeButton(R.string.btn_seguir_jugando, null)
            .show()
    }

    companion object {
        private const val RETRASO_COMPARACION_MS = 700L
        private const val RETRASO_FIN_MS = 450L
        private const val MILIS_POR_SEGUNDO = 1000L
        private const val FORMATO_FECHA = "dd/MM/yyyy HH:mm"
    }
}
