package com.mastermartini.app.model

/** Contenido tal como lo entrega el microservicio (JSON). El id numérico lo asigna el servidor. */
data class ContenidoDto(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val categoria: String,
    val duracion: String,
    val nivel: String,
    val aprenderas: List<String>? = null,
    val urlVideo: String? = null
)

/** Cuerpo de las solicitudes POST y PUT (sin id: lo asigna el servidor o va en la URL). */
data class ContenidoSolicitud(
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val categoria: String,
    val duracion: String,
    val nivel: String,
    val aprenderas: List<String>,
    val urlVideo: String?
)
