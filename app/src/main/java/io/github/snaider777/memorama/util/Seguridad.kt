package io.github.snaider777.memorama.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object Seguridad {

    private const val ALGORITMO = "PBKDF2WithHmacSHA256"
    private const val ITERACIONES = 12_000
    private const val LONGITUD_BITS = 256
    private const val BYTES_SAL = 16

    private val aleatorio = SecureRandom()

    fun generarSal(): String {
        val sal = ByteArray(BYTES_SAL)
        aleatorio.nextBytes(sal)
        return Base64.getEncoder().encodeToString(sal)
    }

    fun hash(contrasena: String, sal: String): String {
        val especificacion = PBEKeySpec(
            contrasena.toCharArray(),
            Base64.getDecoder().decode(sal),
            ITERACIONES,
            LONGITUD_BITS
        )
        return try {
            val derivada = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).encoded
            Base64.getEncoder().encodeToString(derivada)
        } finally {
            especificacion.clearPassword()
        }
    }

    fun verificar(contrasena: String, sal: String, hashGuardado: String): Boolean {
        val calculado = Base64.getDecoder().decode(hash(contrasena, sal))
        val guardado = Base64.getDecoder().decode(hashGuardado)
        return MessageDigest.isEqual(calculado, guardado)
    }
}
