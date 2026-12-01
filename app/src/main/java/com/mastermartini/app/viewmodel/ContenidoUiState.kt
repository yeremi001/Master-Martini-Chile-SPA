package com.mastermartini.app.viewmodel

import com.mastermartini.app.data.OrigenCatalogo
import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.Contenido
import com.mastermartini.app.model.TipoContenido
import com.mastermartini.app.util.filtrarContenidos

/** Estado del catálogo: lista, búsqueda, filtro, formulario de gestión y confirmación de borrado. */
data class ContenidoUiState(
    val cargando: Boolean = true,
    val contenidos: List<Contenido> = emptyList(),
    /** SERVIDOR = datos del microservicio; RESPALDO_LOCAL = el servidor no respondió. */
    val origen: OrigenCatalogo = OrigenCatalogo.SERVIDOR,
    val busqueda: String = "",
    val tipo: TipoContenido? = null,
    /** Formulario abierto para agregar o editar; null si está cerrado. */
    val formulario: FormularioContenidoState? = null,
    /** Contenido que espera confirmación para eliminarse. */
    val porEliminar: Contenido? = null,
    /** Mensaje breve para el Snackbar (éxito o error de una operación). */
    val mensaje: String? = null
) {
    val resultados: List<Contenido> get() = filtrarContenidos(contenidos, busqueda, tipo)

    fun porId(id: Int): Contenido? = contenidos.firstOrNull { it.id == id }
}

/** Estado del formulario de agregar/editar contenido. */
data class FormularioContenidoState(
    /** null = contenido nuevo; con valor = se está editando ese id. */
    val idEditando: Int? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val tipo: TipoContenido? = null,
    val categoria: Categoria? = null,
    val duracion: String = "",
    val nivel: String = "",
    /** Una línea por cada punto de "Qué aprenderás". */
    val aprenderas: String = "",
    val urlVideo: String = "",
    val tituloError: String? = null,
    val descripcionError: String? = null,
    val tipoError: String? = null,
    val categoriaError: String? = null,
    val duracionError: String? = null,
    val nivelError: String? = null,
    val urlVideoError: String? = null,
    val guardando: Boolean = false
) {
    val esEdicion: Boolean get() = idEditando != null

    fun hayErrores(): Boolean = listOfNotNull(
        tituloError, descripcionError, tipoError, categoriaError, duracionError, nivelError, urlVideoError
    ).isNotEmpty()
}
