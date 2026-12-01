package com.mastermartini.app

import com.mastermartini.app.data.ContenidoLocal
import com.mastermartini.app.model.TipoContenido
import com.mastermartini.app.util.filtrarContenidos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Búsqueda y filtro por tipo del catálogo. */
class FiltroContenidoTest {
    private val todos = ContenidoLocal.todos

    @Test fun sinFiltrosDevuelveTodo() = assertEquals(todos.size, filtrarContenidos(todos, "", null).size)

    @Test fun filtraPorTipo() {
        val videos = filtrarContenidos(todos, "", TipoContenido.VIDEO)
        assertTrue(videos.isNotEmpty())
        assertTrue(videos.all { it.tipo == TipoContenido.VIDEO })
    }

    @Test fun buscaPorTituloSinDistinguirMayusculas() {
        val r = filtrarContenidos(todos, "BROWNIE", null)
        assertEquals(1, r.size)
        assertEquals(1, r.first().id)
    }

    @Test fun buscaPorEtiquetaDeCategoria() {
        val r = filtrarContenidos(todos, "Heladería", null)
        assertTrue(r.isNotEmpty())
    }

    @Test fun textoSinCoincidenciasDevuelveListaVacia() =
        assertTrue(filtrarContenidos(todos, "zzzz", null).isEmpty())
}
