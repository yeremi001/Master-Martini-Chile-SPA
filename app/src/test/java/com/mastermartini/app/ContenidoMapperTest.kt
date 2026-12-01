package com.mastermartini.app

import com.mastermartini.app.data.aDominio
import com.mastermartini.app.data.aSolicitud
import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.ContenidoDto
import com.mastermartini.app.model.TipoContenido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Conversión entre el JSON del microservicio y el modelo de la app. */
class ContenidoMapperTest {

    private fun dto(tipo: String = "RECETA", categoria: String = "CHOCOLATERIA", id: Long = 1) = ContenidoDto(
        id = id, titulo = "Brownie", descripcion = "Receta simple", tipo = tipo, categoria = categoria,
        duracion = "25 min", nivel = "Básico", aprenderas = listOf("Mezclar"), urlVideo = null
    )

    @Test
    fun dtoValidoSeConvierteAlModeloDeLaApp() {
        val c = dto().aDominio()!!
        assertEquals(TipoContenido.RECETA, c.tipo)
        assertEquals(Categoria.CHOCOLATERIA, c.categoria)
        assertEquals(listOf("Mezclar"), c.aprenderas)
    }

    @Test fun tipoDesconocidoSeDescarta() = assertNull(dto(tipo = "PODCAST").aDominio())

    @Test fun categoriaDesconocidaSeDescarta() = assertNull(dto(categoria = "SUSHI").aDominio())

    @Test
    fun listaNulaDeAprenderasQuedaVacia() {
        val c = dto().copy(aprenderas = null).aDominio()!!
        assertTrue(c.aprenderas.isEmpty())
    }

    @Test
    fun urlEnBlancoSeTrataComoSinVideo() {
        assertNull(dto().copy(urlVideo = "  ").aDominio()!!.urlVideo)
    }

    @Test
    fun contenidoConFotosLocalesLasConservaPorId() {
        // El id 1 (brownie) tiene fotos en drawable: el servidor no las envía, la app las asocia.
        assertTrue(dto(id = 1).aDominio()!!.imagenes.isNotEmpty())
        assertTrue(dto(id = 3).aDominio()!!.imagenes.isEmpty())
    }

    @Test
    fun solicitudUsaLosNombresDeEnumQueEsperaElBackend() {
        val s = dto().aDominio()!!.aSolicitud()
        assertEquals("RECETA", s.tipo)
        assertEquals("CHOCOLATERIA", s.categoria)
    }
}
