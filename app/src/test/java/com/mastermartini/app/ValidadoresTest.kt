package com.mastermartini.app

import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.TamanoNegocio
import com.mastermartini.app.model.TipoNegocio
import com.mastermartini.app.util.Validadores
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Validaciones de los formularios de registro e ingreso. */
class ValidadoresTest {
    @Test fun rutValidoSinErrores() = assertNull(Validadores.rut("12.345.678-5"))
    @Test fun rutConDigitoIncorrecto() = assertNotNull(Validadores.rut("12.345.678-9"))
    @Test fun rutVacio() = assertEquals("El RUT de empresa es obligatorio", Validadores.rut(""))
    @Test fun correoValido() = assertNull(Validadores.correo("cliente@ejemplo.cl"))
    @Test fun correoInvalido() = assertNotNull(Validadores.correo("cliente@"))
    @Test fun telefonoChilenoValido() = assertNull(Validadores.telefono("+56 9 1234 5678"))
    @Test fun telefonoInvalido() = assertNotNull(Validadores.telefono("12345"))
    @Test fun claveCorta() = assertNotNull(Validadores.clave("abc12"))
    @Test fun claveSinNumeros() = assertNotNull(Validadores.clave("abcdefgh"))
    @Test fun claveValida() = assertNull(Validadores.clave("martini2026"))
    @Test fun confirmacionDistinta() = assertNotNull(Validadores.confirmacion("martini2026", "otra"))
    @Test fun confirmacionIgual() = assertNull(Validadores.confirmacion("martini2026", "martini2026"))
    @Test fun nombreConNumerosEsInvalido() = assertNotNull(Validadores.nombre("Ana 123"))
    @Test fun nombreValido() = assertNull(Validadores.nombre("Ana Pérez"))
    @Test fun tipoNegocioObligatorio() = assertNotNull(Validadores.tipoNegocio(null))
    @Test fun tamanoSeleccionadoEsValido() = assertNull(Validadores.tamano(TamanoNegocio.MICRO))
    @Test fun tipoNegocioSeleccionadoEsValido() = assertNull(Validadores.tipoNegocio(TipoNegocio.CASINO))
    @Test fun terminosNoAceptados() = assertNotNull(Validadores.terminos(false))
    @Test fun interesesVaciosSonInvalidos() = assertNotNull(Validadores.intereses(emptySet()))
    @Test fun interesesConSeleccionSonValidos() = assertNull(Validadores.intereses(setOf(Categoria.HELADERIA)))
}
