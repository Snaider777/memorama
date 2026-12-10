package io.github.snaider777.memorama.data.api

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface CartasApi {
    @GET("api/cartas")
    fun listarCartas(
        @Query("limite") limite: Int,
        @Query("aleatorio") aleatorio: Boolean
    ): Call<RespuestaCartas>
}
