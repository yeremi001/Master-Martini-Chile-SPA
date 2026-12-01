package com.mastermartini.app

import com.mastermartini.app.data.CatalogoRepository
import com.mastermartini.app.data.ContenidoLocal
import com.mastermartini.app.data.OrigenCatalogo
import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.ContenidoDto
import com.mastermartini.app.model.ContenidoSolicitud
import com.mastermartini.app.model.Rol
import com.mastermartini.app.model.TipoContenido
import com.mastermartini.app.network.ApiService
import com.mastermartini.app.viewmodel.ContenidoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/**
 * Pruebas del ViewModel del catálogo con un servidor falso (sin red ni emulador).
 * El ApiService falso guarda los contenidos en una lista en memoria.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContenidoViewModelTest {

    private class ApiFalsa(var servidorApagado: Boolean = false) : ApiService {
        val datos = mutableListOf(
            ContenidoDto(1, "Brownie de chocolate", "Receta simple de brownie", "RECETA", "CHOCOLATERIA",
                "25 min", "Básico", listOf("Mezclar"), null)
        )

        private fun revisarServidor() {
            if (servidorApagado) throw IOException("Sin conexión")
        }

        private fun aDto(id: Long, s: ContenidoSolicitud) = ContenidoDto(
            id, s.titulo, s.descripcion, s.tipo, s.categoria, s.duracion, s.nivel, s.aprenderas, s.urlVideo
        )

        override suspend fun obtenerContenidos(): List<ContenidoDto> {
            revisarServidor()
            return datos.toList()
        }

        override suspend fun crearContenido(contenido: ContenidoSolicitud): Response<ContenidoDto> {
            revisarServidor()
            val nuevo = aDto((datos.maxOfOrNull { it.id } ?: 0) + 1, contenido)
            datos += nuevo
            return Response.success(201, nuevo)
        }

        override suspend fun actualizarContenido(id: Long, contenido: ContenidoSolicitud): Response<ContenidoDto> {
            revisarServidor()
            val indice = datos.indexOfFirst { it.id == id }
            if (indice == -1) return Response.error(404, "".toResponseBody())
            val actualizado = aDto(id, contenido)
            datos[indice] = actualizado
            return Response.success(actualizado)
        }

        override suspend fun eliminarContenido(id: Long): Response<Unit> {
            revisarServidor()
            return if (datos.removeIf { it.id == id }) Response.success(204, Unit)
            else Response.error(404, "".toResponseBody())
        }
    }

    private lateinit var api: ApiFalsa
    private lateinit var viewModel: ContenidoViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        api = ApiFalsa()
        viewModel = ContenidoViewModel(CatalogoRepository(api))
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun llenarFormularioValido() {
        viewModel.abrirNuevo()
        viewModel.onTituloChange("Pan amasado")
        viewModel.onDescripcionChange("Receta de pan amasado chileno")
        viewModel.onTipoFormChange(TipoContenido.RECETA)
        viewModel.onCategoriaChange(Categoria.HORNEO)
        viewModel.onDuracionChange("40 min")
        viewModel.onNivelChange("Básico")
    }

    @Test
    fun alIniciar_cargaLosContenidosDelServidor() {
        val estado = viewModel.uiState.value
        assertEquals(1, estado.contenidos.size)
        assertEquals(OrigenCatalogo.SERVIDOR, estado.origen)
    }

    @Test
    fun servidorApagado_usaLosDatosDeRespaldoLocales() {
        api.servidorApagado = true
        viewModel.cargar()

        val estado = viewModel.uiState.value
        assertEquals(OrigenCatalogo.RESPALDO_LOCAL, estado.origen)
        assertEquals(ContenidoLocal.todos.size, estado.contenidos.size)
    }

    @Test
    fun formularioVacio_muestraErroresYNoLlamaAlServidor() {
        viewModel.abrirNuevo()
        viewModel.guardar(Rol.CHEF)

        val form = viewModel.uiState.value.formulario
        assertNotNull(form?.tituloError)
        assertNotNull(form?.tipoError)
        assertNotNull(form?.nivelError)
        assertEquals(1, api.datos.size)
    }

    @Test
    fun chefGuardaContenidoValido_loAgregaYCierraElFormulario() {
        llenarFormularioValido()
        viewModel.guardar(Rol.CHEF)

        val estado = viewModel.uiState.value
        assertNull(estado.formulario)
        assertEquals(2, estado.contenidos.size)
        assertEquals(Categoria.HORNEO, estado.contenidos.last().categoria)
        assertTrue(estado.mensaje!!.contains("agregado"))
        assertEquals(2, api.datos.size)
    }

    @Test
    fun clienteNoPuedeAgregarContenidos() {
        llenarFormularioValido()
        viewModel.guardar(Rol.USUARIO)

        assertEquals(1, api.datos.size)
        assertTrue(viewModel.uiState.value.mensaje!!.contains("permite"))
    }

    @Test
    fun editarContenido_actualizaElTituloEnElServidor() {
        viewModel.abrirEdicion(viewModel.uiState.value.contenidos.first())
        viewModel.onTituloChange("Brownie premium")
        viewModel.guardar(Rol.CHEF)

        assertEquals("Brownie premium", viewModel.uiState.value.contenidos.first().titulo)
        assertEquals("Brownie premium", api.datos.first().titulo)
    }

    @Test
    fun administradorEliminaContenido() {
        viewModel.pedirEliminar(viewModel.uiState.value.contenidos.first())
        viewModel.confirmarEliminar(Rol.ADMIN)

        assertTrue(viewModel.uiState.value.contenidos.isEmpty())
        assertTrue(api.datos.isEmpty())
    }

    @Test
    fun chefNoPuedeEliminarContenido() {
        viewModel.pedirEliminar(viewModel.uiState.value.contenidos.first())
        viewModel.confirmarEliminar(Rol.CHEF)

        assertEquals(1, api.datos.size)
        assertTrue(viewModel.uiState.value.mensaje!!.contains("Administrador"))
    }

    @Test
    fun servidorApagadoAlGuardar_muestraMensajeYMantieneElFormulario() {
        llenarFormularioValido()
        api.servidorApagado = true
        viewModel.guardar(Rol.CHEF)

        val estado = viewModel.uiState.value
        assertNotNull(estado.formulario)
        assertEquals(false, estado.formulario!!.guardando)
        assertTrue(estado.mensaje!!.contains("backend"))
    }

    @Test
    fun busquedaYFiltroReducenLosResultados() {
        viewModel.onBusquedaChange("zzzz")
        assertTrue(viewModel.uiState.value.resultados.isEmpty())

        viewModel.onBusquedaChange("")
        viewModel.onTipoChange(TipoContenido.VIDEO)
        assertTrue(viewModel.uiState.value.resultados.isEmpty()) // el servidor falso solo tiene una receta
    }
}
