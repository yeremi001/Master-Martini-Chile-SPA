package com.mastermartini.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mastermartini.app.data.CatalogoRepository
import com.mastermartini.app.data.ErrorServidorException
import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.Contenido
import com.mastermartini.app.model.Rol
import com.mastermartini.app.model.TipoContenido
import com.mastermartini.app.util.ValidadorContenido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Catálogo de contenidos y su gestión (agregar, editar, eliminar) contra el
 * microservicio Spring Boot mediante Retrofit.
 *
 * El repositorio entra por parámetro (con valor por defecto) para poder usar uno
 * con un servidor falso en las pruebas unitarias.
 */
class ContenidoViewModel(
    private val repository: CatalogoRepository = CatalogoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContenidoUiState())
    val uiState: StateFlow<ContenidoUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val resultado = repository.obtener()
            _uiState.update {
                it.copy(cargando = false, contenidos = resultado.contenidos, origen = resultado.origen)
            }
        }
    }

    // ---------- Búsqueda y filtro ----------

    fun onBusquedaChange(valor: String) = _uiState.update { it.copy(busqueda = valor) }

    fun onTipoChange(valor: TipoContenido?) = _uiState.update { it.copy(tipo = valor) }

    // ---------- Formulario ----------

    fun abrirNuevo() = _uiState.update { it.copy(formulario = FormularioContenidoState()) }

    fun abrirEdicion(contenido: Contenido) = _uiState.update {
        it.copy(
            formulario = FormularioContenidoState(
                idEditando = contenido.id,
                titulo = contenido.titulo,
                descripcion = contenido.descripcion,
                tipo = contenido.tipo,
                categoria = contenido.categoria,
                duracion = contenido.duracion,
                nivel = contenido.nivel,
                aprenderas = contenido.aprenderas.joinToString("\n"),
                urlVideo = contenido.urlVideo.orEmpty()
            )
        )
    }

    fun cerrarFormulario() = _uiState.update { it.copy(formulario = null) }

    fun onTituloChange(v: String) = editarFormulario { it.copy(titulo = v, tituloError = null) }
    fun onDescripcionChange(v: String) = editarFormulario { it.copy(descripcion = v, descripcionError = null) }
    fun onTipoFormChange(v: TipoContenido) = editarFormulario { it.copy(tipo = v, tipoError = null) }
    fun onCategoriaChange(v: Categoria) = editarFormulario { it.copy(categoria = v, categoriaError = null) }
    fun onDuracionChange(v: String) = editarFormulario { it.copy(duracion = v, duracionError = null) }
    fun onNivelChange(v: String) = editarFormulario { it.copy(nivel = v, nivelError = null) }
    fun onAprenderasChange(v: String) = editarFormulario { it.copy(aprenderas = v) }
    fun onUrlVideoChange(v: String) = editarFormulario { it.copy(urlVideo = v, urlVideoError = null) }

    /** Valida y, si todo está bien, crea (POST) o actualiza (PUT) el contenido en el servidor. */
    fun guardar(rol: Rol) {
        if (!rol.puedeGestionar) {
            avisar("Tu perfil no permite agregar ni editar contenidos.")
            return
        }
        val form = _uiState.value.formulario ?: return
        if (form.guardando) return

        val validado = form.copy(
            tituloError = ValidadorContenido.titulo(form.titulo),
            descripcionError = ValidadorContenido.descripcion(form.descripcion),
            tipoError = ValidadorContenido.tipo(form.tipo),
            categoriaError = ValidadorContenido.categoria(form.categoria),
            duracionError = ValidadorContenido.duracion(form.duracion),
            nivelError = ValidadorContenido.nivel(form.nivel),
            urlVideoError = ValidadorContenido.urlVideo(form.urlVideo)
        )
        if (validado.hayErrores()) {
            _uiState.update { it.copy(formulario = validado) }
            return
        }

        val contenido = Contenido(
            id = form.idEditando ?: 0,
            titulo = form.titulo.trim(),
            descripcion = form.descripcion.trim(),
            tipo = form.tipo!!,
            categoria = form.categoria!!,
            duracion = form.duracion.trim(),
            nivel = form.nivel,
            aprenderas = ValidadorContenido.puntosDeAprendizaje(form.aprenderas),
            urlVideo = form.urlVideo.trim().ifEmpty { null }
        )

        editarFormulario { it.copy(guardando = true) }

        viewModelScope.launch {
            try {
                val idEditando = form.idEditando
                if (idEditando == null) {
                    val creado = repository.crear(contenido)
                    _uiState.update {
                        it.copy(
                            contenidos = it.contenidos + creado,
                            formulario = null,
                            mensaje = "Contenido \"${creado.titulo}\" agregado."
                        )
                    }
                } else {
                    val actualizado = repository.actualizar(contenido)
                    _uiState.update { estado ->
                        estado.copy(
                            contenidos = estado.contenidos.map { if (it.id == idEditando) actualizado else it },
                            formulario = null,
                            mensaje = "Contenido \"${actualizado.titulo}\" actualizado."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                editarFormulario { it.copy(guardando = false) }
                avisar(mensajeDeError(e))
            }
        }
    }

    // ---------- Eliminar ----------

    fun pedirEliminar(contenido: Contenido) = _uiState.update { it.copy(porEliminar = contenido) }

    fun cancelarEliminar() = _uiState.update { it.copy(porEliminar = null) }

    fun confirmarEliminar(rol: Rol) {
        val contenido = _uiState.value.porEliminar ?: return
        _uiState.update { it.copy(porEliminar = null) }
        if (!rol.puedeEliminar) {
            avisar("Solo el Administrador puede eliminar contenidos.")
            return
        }

        viewModelScope.launch {
            try {
                repository.eliminar(contenido.id)
                _uiState.update { estado ->
                    estado.copy(
                        contenidos = estado.contenidos.filterNot { it.id == contenido.id },
                        mensaje = "Contenido \"${contenido.titulo}\" eliminado."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                avisar(mensajeDeError(e))
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    private fun avisar(texto: String) = _uiState.update { it.copy(mensaje = texto) }

    private fun editarFormulario(cambio: (FormularioContenidoState) -> FormularioContenidoState) =
        _uiState.update { estado -> estado.copy(formulario = estado.formulario?.let(cambio)) }

    private fun mensajeDeError(e: Exception): String = when (e) {
        is ErrorServidorException -> e.message ?: "Error del servidor."
        else -> "No se pudo conectar con el servidor. Revisa que el backend esté encendido."
    }
}
