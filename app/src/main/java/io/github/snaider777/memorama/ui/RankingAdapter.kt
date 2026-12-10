package io.github.snaider777.memorama.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import io.github.snaider777.memorama.R
import io.github.snaider777.memorama.data.PosicionRanking
import io.github.snaider777.memorama.databinding.ItemRankingBinding

class RankingAdapter : ListAdapter<PosicionRanking, RankingAdapter.Fila>(Comparador) {

    class Fila(val binding: ItemRankingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Fila =
        Fila(ItemRankingBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(fila: Fila, posicion: Int) {
        val item = getItem(posicion)
        val contexto = fila.itemView.context
        with(fila.binding) {
            txtPosicion.text = (posicion + 1).toString()
            txtPosicion.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(contexto, colorMedalla(posicion)))
            txtNombre.text = item.nombre
            txtFecha.text = item.fecha
            txtTiempo.text = formatearTiempo(item.tiempoSegundos.toLong())
            txtMovimientos.text = contexto.getString(R.string.ranking_movimientos, item.movimientos)
        }
    }

    private fun colorMedalla(posicion: Int): Int = when (posicion) {
        0 -> R.color.dorado
        1 -> R.color.plata
        2 -> R.color.bronce
        else -> R.color.crema_variante
    }

    private object Comparador : DiffUtil.ItemCallback<PosicionRanking>() {
        override fun areItemsTheSame(anterior: PosicionRanking, nuevo: PosicionRanking): Boolean = anterior == nuevo
        override fun areContentsTheSame(anterior: PosicionRanking, nuevo: PosicionRanking): Boolean = anterior == nuevo
    }
}
