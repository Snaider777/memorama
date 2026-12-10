package io.github.snaider777.memorama.data.api

import com.google.gson.Gson
import com.google.gson.JsonParseException
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import java.io.IOException

class ServidorCartasInterceptor(
    private val leerRecurso: (String) -> String,
    private val mezclar: (List<EntradaCatalogo>) -> List<EntradaCatalogo> = { it.shuffled() }
) : Interceptor {

    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val solicitud = chain.request()
        return when {
            solicitud.method() != "GET" -> responder(solicitud, 405, error("Método no permitido"))
            solicitud.url().encodedPath() == RUTA_CARTAS -> listarCartas(solicitud, solicitud.url())
            else -> responder(solicitud, 404, error("Recurso no encontrado"))
        }
    }

    private fun listarCartas(solicitud: Request, url: HttpUrl): Response {
        val entradas = leerCatalogo()
            ?: return responder(solicitud, 500, error("Catálogo de cartas no disponible"))
        val limite = url.queryParameter("limite")?.toIntOrNull() ?: entradas.size
        if (limite <= 0 || limite > entradas.size) {
            return responder(solicitud, 400, error("Se pidieron $limite cartas y el catálogo tiene ${entradas.size}"))
        }
        val aleatorio = url.queryParameter("aleatorio")?.toBoolean() ?: false
        val seleccion = (if (aleatorio) mezclar(entradas) else entradas).take(limite)
        val cartas = seleccion.map { CartaDto(it.id, it.nombre, uriAsset(it.archivo)) }
        return responder(solicitud, 200, gson.toJson(RespuestaCartas(cartas.size, cartas)))
    }

    private fun leerCatalogo(): List<EntradaCatalogo>? =
        try {
            gson.fromJson(leerRecurso(ARCHIVO_CATALOGO), CatalogoCartas::class.java)?.cartas
        } catch (e: IOException) {
            null
        } catch (e: JsonParseException) {
            null
        }

    private fun error(mensaje: String): String = gson.toJson(mapOf("error" to mensaje))

    private fun responder(solicitud: Request, codigo: Int, cuerpo: String): Response =
        Response.Builder()
            .request(solicitud)
            .protocol(Protocol.HTTP_1_1)
            .code(codigo)
            .message(if (codigo == 200) "OK" else "Error")
            .body(ResponseBody.create(TIPO_JSON, cuerpo))
            .build()

    companion object {
        const val URL_BASE = "https://memorama.local/"
        private const val RUTA_CARTAS = "/api/cartas"
        private const val ARCHIVO_CATALOGO = "api/cartas.json"
        private const val PREFIJO_ASSETS = "file:///android_asset/"
        private val TIPO_JSON = MediaType.parse("application/json; charset=utf-8")

        fun uriAsset(archivo: String): String = PREFIJO_ASSETS + archivo
    }
}
