package io.github.snaider777.memorama.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun `acepta correos con formato valido`() {
        listOf("ana@correo.com", "j.perez+memo@uni.edu.sv", " ANA@Correo.com ").forEach {
            assertTrue(it, Validaciones.correoValido(it))
        }
    }

    @Test
    fun `rechaza correos mal formados`() {
        listOf("", "ana", "ana@", "@correo.com", "ana@correo", "ana correo@x.com", "ana@correo.c").forEach {
            assertFalse(it, Validaciones.correoValido(it))
        }
    }

    @Test
    fun `normaliza el correo para guardarlo y buscarlo`() {
        assertEquals("ana@correo.com", Validaciones.normalizarCorreo("  Ana@Correo.COM "))
    }

    @Test
    fun `valida el nombre de jugador`() {
        listOf("Ana", "Luis_2", "María José").forEach { assertTrue(it, Validaciones.usuarioValido(it)) }
        listOf("ab", "a".repeat(21), "ana!", "").forEach { assertFalse(it, Validaciones.usuarioValido(it)) }
    }

    @Test
    fun `exige una contrasena de al menos seis caracteres`() {
        assertFalse(Validaciones.contrasenaValida("12345"))
        assertTrue(Validaciones.contrasenaValida("123456"))
    }
}
