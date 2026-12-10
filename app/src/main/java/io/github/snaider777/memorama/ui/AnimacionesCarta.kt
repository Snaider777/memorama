package io.github.snaider777.memorama.ui

import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isInvisible
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.databinding.ItemCartaBinding
import com.google.android.material.card.MaterialCardView

object AnimacionesCarta {

    private const val MEDIO_GIRO_MS = 140L
    private const val PULSO_MS = 150L
    private const val ENTRADA_MS = 240L
    private const val RETRASO_ENTRADA_MS = 22L
    private const val CAMBIO_TEXTO_MS = 110L
    private const val DISTANCIA_CAMARA = 8000f
    private const val ESCALA_PULSO = 1.08f
    private const val ESCALA_ENTRADA = 0.85f
    private const val ALFA_TURNO_INACTIVO = 0.6f

    fun voltear(carta: ItemCartaBinding, mostrarCara: Boolean, alTerminar: () -> Unit = {}) {
        val tarjeta = carta.root
        tarjeta.animate().cancel()
        tarjeta.alpha = 1f
        tarjeta.scaleX = 1f
        tarjeta.scaleY = 1f
        tarjeta.cameraDistance = DISTANCIA_CAMARA * tarjeta.resources.displayMetrics.density
        tarjeta.animate()
            .rotationY(90f)
            .setStartDelay(0)
            .setDuration(MEDIO_GIRO_MS)
            .setInterpolator(AccelerateInterpolator())
            .withEndAction {
                carta.imgCara.isInvisible = !mostrarCara
                carta.imgDorso.isInvisible = mostrarCara
                tarjeta.rotationY = -90f
                tarjeta.animate()
                    .rotationY(0f)
                    .setStartDelay(0)
                    .setDuration(MEDIO_GIRO_MS)
                    .setInterpolator(DecelerateInterpolator())
                    .withEndAction(alTerminar)
                    .start()
            }
            .start()
    }

    fun celebrarPareja(tarjeta: MaterialCardView) {
        tarjeta.strokeWidth = tarjeta.resources.getDimensionPixelSize(R.dimen.borde_pareja)
        tarjeta.animate()
            .scaleX(ESCALA_PULSO)
            .scaleY(ESCALA_PULSO)
            .setStartDelay(0)
            .setDuration(PULSO_MS)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                tarjeta.animate().scaleX(1f).scaleY(1f).setDuration(PULSO_MS).start()
            }
            .start()
    }

    fun entrada(vista: View, orden: Int) {
        vista.alpha = 0f
        vista.scaleX = ESCALA_ENTRADA
        vista.scaleY = ESCALA_ENTRADA
        vista.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(orden * RETRASO_ENTRADA_MS)
            .setDuration(ENTRADA_MS)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    fun marcarTurno(tarjeta: MaterialCardView, activa: Boolean) {
        val contexto = tarjeta.context
        tarjeta.strokeColor = ContextCompat.getColor(contexto, if (activa) R.color.vino else R.color.contorno_suave)
        tarjeta.strokeWidth = tarjeta.resources.getDimensionPixelSize(
            if (activa) R.dimen.borde_pareja else R.dimen.borde_fino
        )
        tarjeta.setCardBackgroundColor(
            ContextCompat.getColor(contexto, if (activa) R.color.vino_contenedor else R.color.blanco)
        )
        tarjeta.animate()
            .alpha(if (activa) 1f else ALFA_TURNO_INACTIVO)
            .setStartDelay(0)
            .setDuration(ENTRADA_MS)
            .start()
    }

    fun cambiarTexto(texto: TextView, nuevo: String) {
        if (texto.text.toString() == nuevo) return
        texto.animate().cancel()
        texto.animate()
            .alpha(0f)
            .setStartDelay(0)
            .setDuration(CAMBIO_TEXTO_MS)
            .withEndAction {
                texto.text = nuevo
                texto.animate().alpha(1f).setDuration(CAMBIO_TEXTO_MS).start()
            }
            .start()
    }
}
