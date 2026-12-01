package com.mastermartini.app.data

import com.mastermartini.app.model.PostreDetalle
import com.mastermartini.app.model.PostreResumen
import com.mastermartini.app.network.ApiExternaService
import com.mastermartini.app.network.ClienteApiExterna

/** Obtiene postres de la API externa TheMealDB. */
class PostresRepository(
    private val api: ApiExternaService = ClienteApiExterna.api
) {

    suspend fun obtenerPostres(): List<PostreResumen> =
        api.obtenerPostres().postres.orEmpty().sortedBy { it.nombre }

    /** Devuelve null si la API no encuentra el postre. */
    suspend fun obtenerDetalle(id: String): PostreDetalle? =
        api.obtenerDetalle(id).postres?.firstOrNull()?.let { PostreDetalle.desdeMapa(it) }
}
