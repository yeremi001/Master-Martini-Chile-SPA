package com.mastermartini.app

import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.TipoContenido
import com.mastermartini.app.util.ValidadorContenido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Reglas del formulario de gestión de contenidos. */
class ValidadorContenidoTest {
    @Test fun tituloVacio() = assertNotNull(ValidadorContenido.titulo("  "))
    @Test fun tituloCorto() = assertNotNull(ValidadorContenido.titulo("abc"))
    @Test fun tituloValido() = assertNull(ValidadorContenido.titulo("Pan amasado"))
    @Test fun tituloDemasiadoLargo() = assertNotNull(ValidadorContenido.titulo("a".repeat(81)))
    @Test fun descripcionCorta() = assertNotNull(ValidadorContenido.descripcion("corta"))
    @Test fun descripcionValida() = assertNull(ValidadorContenido.descripcion("Receta clásica de pan amasado"))
    @Test fun tipoObligatorio() = assertNotNull(ValidadorContenido.tipo(null))
    @Test fun tipoSeleccionado() = assertNull(ValidadorContenido.tipo(TipoContenido.VIDEO))
    @Test fun categoriaObligatoria() = assertNotNull(ValidadorContenido.categoria(null))
    @Test fun categoriaSeleccionada() = assertNull(ValidadorContenido.categoria(Categoria.GALLETAS))
    @Test fun duracionVacia() = assertNotNull(ValidadorContenido.duracion(""))
    @Test fun duracionValida() = assertNull(ValidadorContenido.duracion("25 min"))
    @Test fun nivelFueraDeLista() = assertNotNull(ValidadorContenido.nivel("Experto"))
    @Test fun nivelValido() = assertNull(ValidadorContenido.nivel("Intermedio"))
    @Test fun urlVacioEsValido() = assertNull(ValidadorContenido.urlVideo(""))
    @Test fun urlYoutubeValida() = assertNull(ValidadorContenido.urlVideo("https://www.youtube.com/watch?v=abc12345"))
    @Test fun urlCortaYoutubeValida() = assertNull(ValidadorContenido.urlVideo("https://youtu.be/abc12345"))
    @Test fun urlQueNoEsYoutube() = assertNotNull(ValidadorContenido.urlVideo("https://ejemplo.cl/video"))

    @Test
    fun puntosDeAprendizajeIgnoraLineasVaciasYVinetas() {
        val puntos = ValidadorContenido.puntosDeAprendizaje("• Amasado\n\n  Reposo  \n")
        assertEquals(listOf("Amasado", "Reposo"), puntos)
    }
}
