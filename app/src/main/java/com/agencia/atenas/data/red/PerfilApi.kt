package com.agencia.atenas.data.red

import okhttp3.Credentials
import com.google.gson.annotations.SerializedName
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.agencia.atenas.utils.SesionActual
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header

data class PerfilRemoto(@SerializedName("id_usuario") val id: Int = 0,
    val usuario: String, val nombre: String, val rol: String, val activo: Int)

interface PerfilApi {
    @GET("api/perfil")
    suspend fun perfil(@Header("Authorization") credenciales: String): Response<PerfilRemoto>
}

object ClienteAtenas {
    // Una sola URL para todas las operaciones. HTTP local está permitido solo en debug.
    const val URL_BASE = "http://10.0.2.2:8080/"
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder().baseUrl(URL_BASE)
            // Incluir null permite quitar la organización o el contacto al editar.
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().serializeNulls().create()))
            .build()
    }
    private val api: PerfilApi by lazy { retrofit.create(PerfilApi::class.java) }
    val servicio: AgenciaApi by lazy { retrofit.create(AgenciaApi::class.java) }

    suspend fun <T> solicitar(peticion: suspend (AgenciaApi, String) -> Response<T>): T {
        val version = SesionActual.version
        val respuesta = peticion(servicio, SesionActual.autorizacion())
        check(version == SesionActual.version) { "La sesión cambió; vuelve a consultar" }
        if (!respuesta.isSuccessful) {
            if (respuesta.code() == 401) throw SesionBackendNoValida()
            val mensaje = run {
                val json = respuesta.errorBody()?.string()
                runCatching { JsonParser.parseString(json).asJsonObject.let { it.get("error")?.asString ?: it.get("mensaje")?.asString } }.getOrNull()
                    ?: "El servidor rechazó la operación (${respuesta.code()})"
            }
            error(mensaje)
        }
        return checkNotNull(respuesta.body()) { "El servidor devolvió una respuesta vacía" }
    }

    suspend fun autenticarConSesion(): PerfilRemoto {
        val respuesta = api.perfil(SesionActual.autorizacion())
        if (respuesta.code() == 401 || respuesta.code() == 403) throw SesionBackendNoValida()
        if (!respuesta.isSuccessful) throw retrofit2.HttpException(respuesta)
        return checkNotNull(respuesta.body())
    }

    suspend fun autenticar(usuario: String, password: String): PerfilRemoto? {
        val respuesta = api.perfil(Credentials.basic(usuario, password, Charsets.UTF_8))
        if (respuesta.code() == 401 || respuesta.code() == 403) return null
        if (!respuesta.isSuccessful) throw retrofit2.HttpException(respuesta)
        return checkNotNull(respuesta.body())
    }
}

class SesionBackendNoValida : IllegalStateException("La sesión no está vigente. Cierra sesión y vuelve a entrar.")
