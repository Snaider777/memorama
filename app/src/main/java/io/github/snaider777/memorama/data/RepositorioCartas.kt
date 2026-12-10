package io.github.snaider777.memorama.data

import android.content.Context
import io.github.snaider777.memorama.data.api.CartasApi
import io.github.snaider777.memorama.data.api.ClienteApiInterna
import io.github.snaider777.memorama.data.api.RespuestaCartas
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RepositorioCartas(private val api: CartasApi) {

    fun obtenerImagenes(cantidad: Int, alTerminar: (Result<List<String>>) -> Unit) {
        api.listarCartas(cantidad, true).enqueue(object : Callback<RespuestaCartas> {
            override fun onResponse(call: Call<RespuestaCartas>, respuesta: Response<RespuestaCartas>) {
                alTerminar(interpretar(respuesta, cantidad))
            }

            override fun onFailure(call: Call<RespuestaCartas>, t: Throwable) {
                alTerminar(Result.failure(t))
            }
        })
    }

    private fun interpretar(respuesta: Response<RespuestaCartas>, cantidad: Int): Result<List<String>> {
        if (!respuesta.isSuccessful) {
            return Result.failure(IllegalStateException("La API interna respondió con código ${respuesta.code()}"))
        }
        val imagenes = respuesta.body()?.cartas.orEmpty().map { it.imagen }
        return if (imagenes.size >= cantidad) {
            Result.success(imagenes.take(cantidad))
        } else {
            Result.failure(IllegalStateException("La API interna devolvió ${imagenes.size} de $cantidad cartas"))
        }
    }

    companion object {
        fun crear(context: Context): RepositorioCartas = RepositorioCartas(ClienteApiInterna.obtener(context))
    }
}
