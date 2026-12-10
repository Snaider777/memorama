package io.github.snaider777.memorama.juego

sealed interface ResultadoVolteo {
    data object Ignorado : ResultadoVolteo
    data class PrimeraCarta(val indice: Int) : ResultadoVolteo
    data class SegundaCarta(val indice: Int) : ResultadoVolteo
}

sealed interface ResultadoComparacion {
    data class Pareja(
        val primera: Int,
        val segunda: Int,
        val jugador: Int,
        val tableroCompleto: Boolean
    ) : ResultadoComparacion

    data class Fallo(
        val primera: Int,
        val segunda: Int,
        val siguienteTurno: Int
    ) : ResultadoComparacion
}

class PartidaMemoria(
    imagenes: List<String>,
    private val jugadores: Int = 1,
    jugadorInicial: Int = 0,
    mezclar: (List<Carta>) -> List<Carta> = { it.shuffled() }
) {

    init {
        require(imagenes.isNotEmpty()) { "Se necesita al menos una imagen" }
        require(jugadores in 1..2) { "La partida admite 1 o 2 jugadores" }
        require(jugadorInicial in 0 until jugadores) { "Jugador inicial fuera de rango" }
    }

    val totalParejas: Int = imagenes.size

    var cartas: List<Carta> = mezclar(
        imagenes.flatMapIndexed { par, imagen -> listOf(Carta(par, imagen), Carta(par, imagen)) }
    )
        private set

    var turno: Int = jugadorInicial
        private set

    var movimientos: Int = 0
        private set

    var parejasPorJugador: List<Int> = List(jugadores) { 0 }
        private set

    private var seleccion: List<Int> = emptyList()

    val parejasEncontradas: Int get() = parejasPorJugador.sum()

    val completada: Boolean get() = parejasEncontradas == totalParejas

    val esperandoComparacion: Boolean get() = seleccion.size == 2

    fun voltear(indice: Int): ResultadoVolteo {
        val carta = cartas.getOrNull(indice) ?: return ResultadoVolteo.Ignorado
        if (esperandoComparacion || carta.estado != EstadoCarta.OCULTA) return ResultadoVolteo.Ignorado
        cartas = cartas.reemplazar(indice, carta.copy(estado = EstadoCarta.VISIBLE))
        seleccion = seleccion + indice
        return if (seleccion.size == 1) {
            ResultadoVolteo.PrimeraCarta(indice)
        } else {
            ResultadoVolteo.SegundaCarta(indice)
        }
    }

    fun resolver(): ResultadoComparacion {
        check(esperandoComparacion) { "Se necesitan dos cartas visibles para comparar" }
        val (primera, segunda) = seleccion
        seleccion = emptyList()
        movimientos++
        return if (cartas[primera].par == cartas[segunda].par) {
            cambiarEstado(primera, segunda, EstadoCarta.EMPAREJADA)
            parejasPorJugador = parejasPorJugador.reemplazar(turno, parejasPorJugador[turno] + 1)
            ResultadoComparacion.Pareja(primera, segunda, turno, completada)
        } else {
            cambiarEstado(primera, segunda, EstadoCarta.OCULTA)
            turno = (turno + 1) % jugadores
            ResultadoComparacion.Fallo(primera, segunda, turno)
        }
    }

    private fun cambiarEstado(primera: Int, segunda: Int, estado: EstadoCarta) {
        cartas = cartas
            .reemplazar(primera, cartas[primera].copy(estado = estado))
            .let { it.reemplazar(segunda, it[segunda].copy(estado = estado)) }
    }

    private fun <T> List<T>.reemplazar(indice: Int, valor: T): List<T> =
        mapIndexed { posicion, actual -> if (posicion == indice) valor else actual }
}
