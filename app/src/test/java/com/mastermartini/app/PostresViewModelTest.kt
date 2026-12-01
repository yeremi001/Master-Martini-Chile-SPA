package com.mastermartini.app

import com.mastermartini.app.data.PostresRepository
import com.mastermartini.app.model.PostreResumen
import com.mastermartini.app.model.RespuestaDetallePostre
import com.mastermartini.app.model.RespuestaPostres
import com.mastermartini.app.network.ApiExternaService
import com.mastermartini.app.viewmodel.EstadoDetalle
import com.mastermartini.app.viewmodel.EstadoPostres
import com.mastermartini.app.viewmodel.PostresViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/** Pruebas del ViewModel que consume la API externa (TheMealDB) con una API falsa. */
@OptIn(ExperimentalCoroutinesApi::class)
class PostresViewModelTest {

    private class ApiExternaFalsa(var sinInternet: Boolean = false) : ApiExternaService {
        override suspend fun obtenerPostres(categoria: String): RespuestaPostres {
            if (sinInternet) throw IOException("Sin internet")
            return RespuestaPostres(
                listOf(PostreResumen("2", "Tiramisu", "u2"), PostreResumen("1", "Apple Pie", "u1"))
            )
        }

        override suspend fun obtenerDetalle(id: String): RespuestaDetallePostre {
            if (sinInternet) throw IOException("Sin internet")
            return RespuestaDetallePostre(
                if (id == "1") listOf(mapOf("idMeal" to "1", "strMeal" to "Apple Pie")) else null
            )
        }
    }

    private lateinit var api: ApiExternaFalsa

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        api = ApiExternaFalsa()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun crear() = PostresViewModel(PostresRepository(api))

    @Test
    fun cargaLosPostresOrdenadosPorNombre() {
        val lista = crear().uiState.value.lista as EstadoPostres.Exito
        assertEquals(listOf("Apple Pie", "Tiramisu"), lista.postres.map { it.nombre })
    }

    @Test
    fun busquedaFiltraSinDistinguirMayusculas() {
        val vm = crear()
        vm.onBusquedaChange("tira")
        assertEquals(listOf("Tiramisu"), vm.uiState.value.postresFiltrados.map { it.nombre })
    }

    @Test
    fun sinInternet_muestraEstadoDeError() {
        api.sinInternet = true
        assertTrue(crear().uiState.value.lista is EstadoPostres.Error)
    }

    @Test
    fun abrirDetalleExistente_quedaListo() {
        val vm = crear()
        vm.abrirDetalle("1")
        val detalle = vm.uiState.value.detalle as EstadoDetalle.Listo
        assertEquals("Apple Pie", detalle.postre.nombre)
    }

    @Test
    fun abrirDetalleInexistente_muestraError() {
        val vm = crear()
        vm.abrirDetalle("999")
        assertTrue(vm.uiState.value.detalle is EstadoDetalle.Error)
    }

    @Test
    fun cerrarDetalle_vuelveAEstadoCerrado() {
        val vm = crear()
        vm.abrirDetalle("1")
        vm.cerrarDetalle()
        assertEquals(EstadoDetalle.Cerrado, vm.uiState.value.detalle)
    }
}
