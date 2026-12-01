package com.mastermartini.app.data

import com.mastermartini.app.model.Contenido
import com.mastermartini.app.network.ApiService
import com.mastermartini.app.network.ClienteRetrofit
import kotlinx.coroutines.CancellationException
import retrofit2.Response

/** Error que devuelve el backend (código HTTP distinto de 2xx). */
class ErrorServidorException(val codigo: Int, mensaje: String) : Exception(mensaje)

enum class OrigenCatalogo { SERVIDOR, RESPALDO_LOCAL }

data class ResultadoCatalogo(val contenidos: List<Contenido>, val origen: OrigenCatalogo)

/**
 * Catálogo de contenidos. Lee y escribe en el microservicio Spring Boot mediante Retrofit.
 * Si el servidor no responde, la lectura usa los datos de respaldo locales para que la app siga funcionando.
 * Recibe el ApiService por parámetro para poder probarlo con uno falso.
 */
class CatalogoRepository(
    private val api: ApiService = ClienteRetrofit.api,
    private val respaldo: List<Contenido> = ContenidoLocal.todos
) {

    suspend fun obtener(): ResultadoCatalogo =
        try {
            ResultadoCatalogo(api.obtenerContenidos().mapNotNull { it.aDominio() }, OrigenCatalogo.SERVIDOR)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ResultadoCatalogo(respaldo, OrigenCatalogo.RESPALDO_LOCAL)
        }

    suspend fun crear(contenido: Contenido): Contenido =
        cuerpoOError(api.crearContenido(contenido.aSolicitud()))

    suspend fun actualizar(contenido: Contenido): Contenido =
        cuerpoOError(api.actualizarContenido(contenido.id.toLong(), contenido.aSolicitud()))

    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarContenido(id.toLong())
        if (!respuesta.isSuccessful) throw errorDe(respuesta.code())
    }

    private fun cuerpoOError(respuesta: Response<com.mastermartini.app.model.ContenidoDto>): Contenido {
        val dominio = respuesta.body()?.aDominio()
        if (!respuesta.isSuccessful || dominio == null) throw errorDe(respuesta.code())
        return dominio
    }

    private fun errorDe(codigo: Int) = ErrorServidorException(
        codigo,
        when (codigo) {
            400 -> "El servidor rechazó los datos del contenido."
            404 -> "El contenido ya no existe en el servidor."
            else -> "El servidor respondió con un error ($codigo)."
        }
    )
}
