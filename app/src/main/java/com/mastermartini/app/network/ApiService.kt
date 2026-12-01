package com.mastermartini.app.network

import com.mastermartini.app.model.ContenidoDto
import com.mastermartini.app.model.ContenidoSolicitud
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio Spring Boot de Master Martini. */
interface ApiService {

    @GET("api/contenidos")
    suspend fun obtenerContenidos(): List<ContenidoDto>

    /** Crea un contenido. El servidor responde 201 con el contenido y su id nuevo. */
    @POST("api/contenidos")
    suspend fun crearContenido(@Body contenido: ContenidoSolicitud): Response<ContenidoDto>

    /** Reemplaza los datos de un contenido. Responde 200, 400 (datos inválidos) o 404. */
    @PUT("api/contenidos/{id}")
    suspend fun actualizarContenido(
        @Path("id") id: Long,
        @Body contenido: ContenidoSolicitud
    ): Response<ContenidoDto>

    /** Elimina un contenido. Responde 204, o 404 si no existe. */
    @DELETE("api/contenidos/{id}")
    suspend fun eliminarContenido(@Path("id") id: Long): Response<Unit>
}
