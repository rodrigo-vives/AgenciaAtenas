package com.agencia.atenas.data.red

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.*

/** Solo contrato HTTP: los cuerpos usan los nombres SQL que espera el servidor. */
interface AgenciaApi {
    @GET("api/usuarios") suspend fun usuarios(@Header("Authorization") auth: String): Response<List<PerfilRemoto>>
    @GET("api/organizaciones") suspend fun organizaciones(@Header("Authorization") auth: String): Response<List<JsonObject>>
    @GET("api/contactos") suspend fun contactos(@Header("Authorization") auth: String): Response<List<JsonObject>>
    @GET("api/oportunidades") suspend fun oportunidades(@Header("Authorization") auth: String): Response<List<JsonObject>>
    @GET("api/oportunidades/{id}") suspend fun oportunidad(@Header("Authorization") auth: String, @Path("id") id: Int): Response<JsonObject>
    @GET("api/oportunidades/{id}/seguimientos") suspend fun seguimientos(@Header("Authorization") auth: String, @Path("id") id: Int): Response<List<JsonObject>>
    @POST("api/organizaciones") suspend fun crearOrganizacion(@Header("Authorization") auth: String, @Body datos: Map<String, @JvmSuppressWildcards Any?>): Response<Map<String, Int>>
    @POST("api/contactos") suspend fun crearContacto(@Header("Authorization") auth: String, @Body datos: Map<String, @JvmSuppressWildcards Any?>): Response<Map<String, Int>>
    @POST("api/oportunidades") suspend fun crearOportunidad(@Header("Authorization") auth: String, @Body datos: Map<String, @JvmSuppressWildcards Any?>): Response<Map<String, Int>>
    @PATCH("api/oportunidades/{id}") suspend fun editarOportunidad(@Header("Authorization") auth: String, @Path("id") id: Int, @Body datos: Map<String, @JvmSuppressWildcards Any?>): Response<Map<String, Int>>
    @PATCH("api/oportunidades/{id}/estado") suspend fun estado(@Header("Authorization") auth: String, @Path("id") id: Int, @Body datos: Map<String, String>): Response<JsonObject>
    @PATCH("api/oportunidades/{id}/responsable") suspend fun asignar(@Header("Authorization") auth: String, @Path("id") id: Int, @Body datos: Map<String, Int>): Response<JsonObject>
    @POST("api/oportunidades/{id}/seguimientos") suspend fun registrar(@Header("Authorization") auth: String, @Path("id") id: Int, @Body datos: Map<String, @JvmSuppressWildcards Any?>): Response<Map<String, Int>>
}
