package com.agencia.atenas.data.ubicaciones

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** Consulta pública de solo lectura. Sin geometrías para descargar únicamente nombres y códigos. */
interface UbicacionesApi {
    @GET("5/query")
    suspend fun obtenerRegiones(
        @Query("where") filtro: String = "1=1",
        @Query("outFields") campos: String = "CUT_REG,REGION,CUT_COM,COMUNA",
        @Query("returnGeometry") geometria: Boolean = false,
        @Query("f") formato: String = "json"
    ): RespuestaUbicacionesDto
}

object ClienteUbicaciones {
    const val URL_BASE = "https://geoide.minvu.cl/server2/rest/services/INFORMACION_EXTERNA/DPA/FeatureServer/"
    // Cliente independiente: nunca recibe Authorization ni las credenciales de Agencia Atenas.
    val api: UbicacionesApi by lazy {
        Retrofit.Builder().baseUrl(URL_BASE).addConverterFactory(GsonConverterFactory.create())
            .build().create(UbicacionesApi::class.java)
    }
}
