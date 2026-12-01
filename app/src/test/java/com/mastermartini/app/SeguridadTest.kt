package com.mastermartini.app

import com.mastermartini.app.util.Seguridad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** La contraseña nunca se guarda en texto plano: se guarda su hash SHA-256. */
class SeguridadTest {
    @Test fun hashConocidoDeSha256() =
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Seguridad.hash("abc"))

    @Test fun hashTiene64CaracteresHexadecimales() =
        assertEquals(64, Seguridad.hash("martini2026").length)

    @Test fun mismaClaveGeneraMismoHash() =
        assertEquals(Seguridad.hash("martini2026"), Seguridad.hash("martini2026"))

    @Test fun clavesDistintasGeneranHashDistinto() =
        assertNotEquals(Seguridad.hash("martini2026"), Seguridad.hash("martini2027"))
}
