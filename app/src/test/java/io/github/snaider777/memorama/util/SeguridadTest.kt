package io.github.snaider777.memorama.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class SeguridadTest {

    @Test
    fun `genera sales aleatorias de 16 bytes`() {
        val primera = Seguridad.generarSal()
        val segunda = Seguridad.generarSal()

        assertNotEquals(primera, segunda)
        assertEquals(16, Base64.getDecoder().decode(primera).size)
    }

    @Test
    fun `el hash es estable con la misma sal y cambia con otra`() {
        val sal = Seguridad.generarSal()

        assertEquals(Seguridad.hash("secreto1", sal), Seguridad.hash("secreto1", sal))
        assertNotEquals(Seguridad.hash("secreto1", sal), Seguridad.hash("secreto1", Seguridad.generarSal()))
    }

    @Test
    fun `verifica la contrasena correcta y rechaza las demas`() {
        val sal = Seguridad.generarSal()
        val guardado = Seguridad.hash("memorama", sal)

        assertTrue(Seguridad.verificar("memorama", sal, guardado))
        assertFalse(Seguridad.verificar("Memorama", sal, guardado))
        assertFalse(Seguridad.verificar("", sal, guardado))
    }

    @Test
    fun `el hash no contiene la contrasena en texto plano`() {
        val guardado = Seguridad.hash("memorama", Seguridad.generarSal())

        assertFalse(guardado.contains("memorama"))
        assertEquals(32, Base64.getDecoder().decode(guardado).size)
    }
}
