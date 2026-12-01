package com.mastermartini.app.model

import com.google.gson.annotations.SerializedName

/*
 * Modelos de la API externa TheMealDB (https://www.themealdb.com), sin clave.
 * Los nombres en inglés vienen de la API; @SerializedName los traduce al español.
 */

/** Respuesta de filter.php?c=Dessert: lista resumida de postres. */
data class RespuestaPostres(
    @SerializedName("meals") val postres: List<PostreResumen>?
)

data class PostreResumen(
    @SerializedName("idMeal") val id: String,
    @SerializedName("strMeal") val nombre: String,
    @SerializedName("strMealThumb") val imagen: String
)

/**
 * Respuesta de lookup.php?i=ID. Los ingredientes llegan en campos sueltos
 * (strIngredient1..20 y strMeasure1..20), por eso cada receta se lee como mapa.
 */
data class RespuestaDetallePostre(
    @SerializedName("meals") val postres: List<Map<String, String?>>?
)

/** Detalle ya ordenado para mostrarlo en pantalla. */
data class PostreDetalle(
    val id: String,
    val nombre: String,
    val origen: String,
    val imagen: String,
    val ingredientes: List<String>,
    val instrucciones: String,
    val urlYoutube: String?
) {
    companion object {
        /** Convierte el mapa crudo de la API en un PostreDetalle (función pura, se prueba con JUnit). */
        fun desdeMapa(datos: Map<String, String?>): PostreDetalle {
            val ingredientes = (1..20).mapNotNull { n ->
                val ingrediente = datos["strIngredient$n"]?.trim().orEmpty()
                val medida = datos["strMeasure$n"]?.trim().orEmpty()
                when {
                    ingrediente.isEmpty() -> null
                    medida.isEmpty() -> ingrediente
                    else -> "$medida $ingrediente"
                }
            }
            return PostreDetalle(
                id = datos["idMeal"].orEmpty(),
                nombre = datos["strMeal"].orEmpty(),
                origen = datos["strArea"]?.takeIf { it.isNotBlank() } ?: "Desconocido",
                imagen = datos["strMealThumb"].orEmpty(),
                ingredientes = ingredientes,
                instrucciones = datos["strInstructions"]?.trim().orEmpty(),
                urlYoutube = datos["strYoutube"]?.takeIf { it.isNotBlank() }
            )
        }
    }
}
