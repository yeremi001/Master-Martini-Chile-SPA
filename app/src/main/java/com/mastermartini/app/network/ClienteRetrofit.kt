package com.mastermartini.app.network

import com.mastermartini.app.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit del backend propio. La URL base se define en gradle.properties
 * (propiedad backendUrl): 10.0.2.2 para el emulador o la IP del PC para un teléfono físico.
 */
object ClienteRetrofit {

    val api: ApiService by lazy {
        // Tiempos cortos: si el servidor está apagado, la app pasa rápido a los datos de respaldo.
        val http = OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
