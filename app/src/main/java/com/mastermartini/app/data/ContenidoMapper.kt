package com.mastermartini.app.data

import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.Contenido
import com.mastermartini.app.model.ContenidoDto
import com.mastermartini.app.model.ContenidoSolicitud
import com.mastermartini.app.model.TipoContenido

/** Convierte la respuesta del servidor en el modelo de la app. Devuelve null si tipo o categoría no existen. */
fun ContenidoDto.aDominio(): Contenido? {
    val tipoApp = TipoContenido.entries.firstOrNull { it.name == tipo } ?: return null
    val categoriaApp = Categoria.entries.firstOrNull { it.name == categoria } ?: return null
    val idApp = id.toInt()
    return Contenido(
        id = idApp,
        titulo = titulo,
        descripcion = descripcion,
        tipo = tipoApp,
        categoria = categoriaApp,
        duracion = duracion,
        nivel = nivel,
        aprenderas = aprenderas.orEmpty(),
        imagenes = ContenidoLocal.imagenesDe(idApp),
        urlVideo = urlVideo?.takeIf { it.isNotBlank() }
    )
}

/** Cuerpo JSON para crear o editar un contenido en el servidor. */
fun Contenido.aSolicitud() = ContenidoSolicitud(
    titulo = titulo.trim(),
    descripcion = descripcion.trim(),
    tipo = tipo.name,
    categoria = categoria.name,
    duracion = duracion.trim(),
    nivel = nivel,
    aprenderas = aprenderas,
    urlVideo = urlVideo
)
