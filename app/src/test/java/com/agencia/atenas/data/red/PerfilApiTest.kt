package com.agencia.atenas.data.red

import com.agencia.atenas.data.red.*

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import okhttp3.Credentials
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Servidor local ficticio: verifica el contrato HTTP sin llamar al backend ni a SQL. */
class PerfilApiTest {
    private lateinit var servidor: HttpServer
    private lateinit var api: PerfilApi
    private val autorizacion = AtomicReference<String>()
    private var codigo = 200
    private var cuerpo = """{"id_usuario":99,"usuario":"ejecutivo1","nombre":"Ejecutivo de prueba","rol":"EJECUTIVO","activo":1}"""

    @Before fun preparar() {
        servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/api/perfil") { solicitud ->
            autorizacion.set(solicitud.requestHeaders.getFirst("Authorization"))
            val datos = cuerpo.toByteArray(Charsets.UTF_8)
            solicitud.responseHeaders.set("Content-Type", "application/json; charset=utf-8")
            solicitud.sendResponseHeaders(codigo, datos.size.toLong())
            solicitud.responseBody.use { it.write(datos) }
        }
        servidor.start()
        api = Retrofit.Builder().baseUrl("http://127.0.0.1:${servidor.address.port}/")
            .addConverterFactory(GsonConverterFactory.create()).build().create(PerfilApi::class.java)
    }

    @After fun terminar() { servidor.stop(0) }

    /**
     * Qué comprueba: Un servidor HTTP ficticio local recibe una consulta Retrofit al perfil.
     * Resultado esperado: La cabecera Basic enviada coincide y los campos JSON se convierten al
     * perfil esperado sin usar el backend real.
     */
    @Test fun consultaPerfilConBasicYLeeElFormatoDelBackend() = runBlocking {
        val basic = Credentials.basic("ejecutivo1", "clave ficticia", Charsets.UTF_8)
        val respuesta = api.perfil(basic)
        assertTrue(respuesta.isSuccessful)
        assertEquals(basic, autorizacion.get())
        val perfil = requireNotNull(respuesta.body())
        assertEquals(99, perfil.id)
        assertEquals("ejecutivo1", perfil.usuario)
        assertEquals("EJECUTIVO", perfil.rol)
        assertEquals(1, perfil.activo)
    }

    /**
     * Qué comprueba: El servidor HTTP de prueba devuelve 401 al consultar perfil con credenciales
     * incorrectas.
     * Resultado esperado: Retrofit conserva el código 401 y no devuelve un perfil válido como cuerpo
     * de éxito.
     */
    @Test fun credencialesIncorrectasNoDevuelvenUnPerfil() = runBlocking {
        codigo = 401
        cuerpo = """{"mensaje":"Credenciales inválidas"}"""
        val respuesta = api.perfil(Credentials.basic("incorrecto", "incorrecta"))
        assertEquals(401, respuesta.code())
        assertNull(respuesta.body())
    }

    /**
     * Qué comprueba: El servidor de prueba entrega un perfil con activo igual a cero.
     * Resultado esperado: La conversión mantiene ese cero para que la capa de autenticación pueda
     * denegar el acceso.
     */
    @Test fun conservaElPerfilInactivoParaQueElRepositorioRechaceElAcceso() = runBlocking {
        cuerpo = """{"usuario":"ejecutivo1","nombre":"Ejecutivo","rol":"EJECUTIVO","activo":0}"""
        assertEquals(0, requireNotNull(api.perfil("Basic ficticio").body()).activo)
    }
}
