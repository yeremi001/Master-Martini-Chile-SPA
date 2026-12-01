package com.mastermartini.app.model

/**
 * Perfiles de acceso de la app. La interfaz y los ViewModels consultan estas
 * propiedades en vez de comparar textos.
 */
enum class Rol(val etiqueta: String, val descripcion: String) {
    USUARIO("Cliente", "Ve el catálogo, guarda favoritos y edita su perfil."),
    CHEF("Chef", "Además agrega y edita contenidos del catálogo."),
    ADMIN("Administrador", "Además elimina contenidos del catálogo.");

    /** Chef y Administrador crean y editan contenidos (POST y PUT al backend). */
    val puedeGestionar: Boolean get() = this == CHEF || this == ADMIN

    /** Solo el Administrador elimina contenidos (DELETE al backend). */
    val puedeEliminar: Boolean get() = this == ADMIN
}
