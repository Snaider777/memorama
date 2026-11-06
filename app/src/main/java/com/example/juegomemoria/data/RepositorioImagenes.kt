package com.example.juegomemoria.data

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Foto(val id: Int?)

interface PicsumApi {
    @GET("v2/list")
    fun listarFotos(
        @Query("page") pagina: Int,
        @Query("limit") limite: Int
    ): Call<List<Foto>>
}

object RepositorioImagenes {

    private val api: PicsumApi = Retrofit.Builder()
        .baseUrl("https://picsum.photos/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PicsumApi::class.java)

    fun obtenerUrls(parejas: Int, pagina: Int, callback: (List<String>?, String?) -> Unit) {
        val limite = if (parejas < 8) 10 else parejas + 5

        api.listarFotos(pagina, limite).enqueue(object : Callback<List<Foto>> {
            override fun onResponse(call: Call<List<Foto>>, respuesta: Response<List<Foto>>) {
                val fotos = respuesta.body()
                if (respuesta.isSuccessful && fotos != null) {
                    val urls = fotos.mapNotNull { it.id }
                        .take(parejas)
                        .map { "https://picsum.photos/id/$it/200/200" }
                    if (urls.size >= parejas) {
                        callback(urls, null)
                    } else {
                        callback(null, "La API devolvió menos imágenes que las necesarias")
                    }
                } else {
                    callback(null, "La API respondió con error")
                }
            }

            override fun onFailure(call: Call<List<Foto>>, t: Throwable) {
                callback(null, "Sin conexión con Picsum Photos")
            }
        })
    }
}
