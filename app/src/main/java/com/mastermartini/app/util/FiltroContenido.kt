package com.mastermartini.app.util

import com.mastermartini.app.model.Contenido
import com.mastermartini.app.model.TipoContenido

/** Filtra el catálogo por tipo y por texto (título o categoría), sin distinguir mayúsculas. */
fun filtrarContenidos(lista: List<Contenido>, texto: String, tipo: TipoContenido?): List<Contenido> {
    val q = texto.trim()
    return lista.filter { c ->
        (tipo == null || c.tipo == tipo) &&
                (q.isEmpty() ||
                        c.titulo.contains(q, ignoreCase = true) ||
                        c.categoria.etiqueta.contains(q, ignoreCase = true))
    }
}
