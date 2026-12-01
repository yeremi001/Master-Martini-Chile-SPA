package com.mastermartini.app.util

import com.mastermartini.app.model.Categoria
import com.mastermartini.app.model.TipoContenido

/**
 * Reglas del formulario para agregar o editar un contenido (Chef y Administrador).
 * Kotlin puro: se prueba con JUnit sin emulador. Cada función devuelve el mensaje de error, o null si es válido.
 */
object ValidadorContenido {

    const val LARGO_MIN_TITULO = 4
    const val LARGO_MAX_TITULO = 80
    const val LARGO_MIN_DESCRIPCION = 10
    const val LARGO_MAX_DESCRIPCION = 1500
    val NIVELES = listOf("Básico", "Intermedio", "Avanzado")

    // youtube.com/watch?v=ID, youtu.be/ID o youtube.com/shorts/ID (con o sin https y www)
    private val URL_YOUTUBE = Regex(
        "^(https?://)?(www\\.|m\\.)?(youtube\\.com/(watch\\?v=|shorts/)|youtu\\.be/)[A-Za-z0-9_-]{6,}.*$"
    )

    fun titulo(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.isEmpty() -> "Escribe el título del contenido."
            limpio.length < LARGO_MIN_TITULO -> "Debe tener al menos $LARGO_MIN_TITULO caracteres."
            limpio.length > LARGO_MAX_TITULO -> "Máximo $LARGO_MAX_TITULO caracteres."
            else -> null
        }
    }

    fun descripcion(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.isEmpty() -> "Escribe una descripción."
            limpio.length < LARGO_MIN_DESCRIPCION -> "Debe tener al menos $LARGO_MIN_DESCRIPCION caracteres."
            limpio.length > LARGO_MAX_DESCRIPCION -> "Máximo $LARGO_MAX_DESCRIPCION caracteres."
            else -> null
        }
    }

    fun tipo(valor: TipoContenido?): String? = if (valor == null) "Selecciona el tipo de contenido." else null

    fun categoria(valor: Categoria?): String? = if (valor == null) "Selecciona la categoría." else null

    fun duracion(valor: String): String? = when {
        valor.isBlank() -> "Indica la duración (ej: 25 min o 6 clases)."
        valor.trim().length > 20 -> "Máximo 20 caracteres."
        else -> null
    }

    fun nivel(valor: String): String? = if (valor in NIVELES) null else "Selecciona el nivel."

    /** El enlace es opcional: vacío es válido; si se escribe debe ser de YouTube. */
    fun urlVideo(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.isEmpty() -> null
            !URL_YOUTUBE.matches(limpio) -> "Debe ser un enlace de YouTube. Ej: https://youtu.be/abc123"
            else -> null
        }
    }

    /** Convierte el texto del formulario (una línea por punto) en la lista "Qué aprenderás". */
    fun puntosDeAprendizaje(texto: String): List<String> =
        texto.lines().map { it.trim().removePrefix("•").trim() }.filter { it.isNotEmpty() }
}
