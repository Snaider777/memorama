package io.github.snaider777.memorama.data.api

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ClienteApiInterna {

    @Volatile
    private var instancia: CartasApi? = null

    fun obtener(context: Context): CartasApi =
        instancia ?: synchronized(this) {
            instancia ?: crearDesdeAssets(context.applicationContext).also { instancia = it }
        }

    fun crearApi(leerRecurso: (String) -> String): CartasApi {
        val cliente = OkHttpClient.Builder()
            .addInterceptor(ServidorCartasInterceptor(leerRecurso))
            .build()
        return Retrofit.Builder()
            .baseUrl(ServidorCartasInterceptor.URL_BASE)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CartasApi::class.java)
    }

    private fun crearDesdeAssets(context: Context): CartasApi {
        val assets = context.assets
        return crearApi { ruta -> assets.open(ruta).bufferedReader().use { it.readText() } }
    }
}
