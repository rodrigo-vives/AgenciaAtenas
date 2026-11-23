package com.agencia.atenas.data.ubicaciones

import com.agencia.atenas.data.ubicaciones.*

import com.agencia.atenas.ui.ubicaciones.UbicacionesFormulario
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class UbicacionesRepositoryTest {
    private fun fila(codigo: String, region: String, comuna: String) =
        ComunaExternaDto(AtributosComunaDto(codigo, region, "codigo", comuna))
    private val ejemplo get() = RespuestaUbicacionesDto(features = listOf(
        fila("13", "Metropolitana de Santiago", "Puente Alto"),
        fila("13", "Metropolitana de Santiago", "Santiago"),
        fila("13", "Metropolitana de Santiago", "puente alto"),
        fila("05", "Valparaíso", "Viña del Mar")))

    private class ApiFalsa(val respuesta: suspend () -> RespuestaUbicacionesDto) : UbicacionesApi {
        var llamadas = 0
        override suspend fun obtenerRegiones(filtro: String, campos: String, geometria: Boolean, formato: String): RespuestaUbicacionesDto {
            llamadas++
            return respuesta()
        }
    }


    @Test fun agrupaPorRegionSinMezclarComunasYQuitaDuplicados() = runBlocking {
        val regiones = UbicacionesRepository(ApiFalsa { ejemplo }).obtener()
        assertEquals(listOf("05", "13"), regiones.map { it.codigo })
        assertEquals(listOf("Puente Alto", "Santiago"), buscarRegion(regiones, "Metropolitana")!!.comunas)
        assertEquals(listOf("Viña del Mar"), buscarRegion(regiones, "Valparaiso")!!.comunas)
    }


    @Test fun comparteCacheYElReintentoFuerzaNuevaConsulta() = runBlocking {
        val api = ApiFalsa { ejemplo }
        val repo = UbicacionesRepository(api)
        repo.obtener(); repo.obtener()
        assertEquals(1, api.llamadas)
        repo.obtener(forzar = true)
        assertEquals(2, api.llamadas)
    }


    @Test fun noEntregaListaParcialSiElServicioIndicaErrorORecorte() = runBlocking {
        for (respuesta in listOf(ejemplo.copy(exceededTransferLimit = true),
            RespuestaUbicacionesDto(error = ErrorUbicacionesDto(500, "Error")), RespuestaUbicacionesDto(features = emptyList()))) {
            var rechazo = false
            try { UbicacionesRepository(ApiFalsa { respuesta }).obtener() }
            catch (_: IllegalArgumentException) { rechazo = true }
            assertTrue(rechazo)
        }
    }


    @Test fun conservaCacheAnteriorSiFallaUnaRecarga() = runBlocking {
        var falla = false
        val api = ApiFalsa { if (falla) throw java.io.IOException() else ejemplo }
        val repo = UbicacionesRepository(api)
        val anteriores = repo.obtener()
        falla = true
        try { repo.obtener(true); fail("Debe informar el fallo") } catch (_: java.io.IOException) { }
        assertEquals(anteriores, repo.obtener())
    }


    @Test fun retrofitConsultaSoloNombresSinEnviarCredencialesDelBackend() = runBlocking {
        val servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val auth = AtomicReference<String>()
        val query = AtomicReference<String>()
        servidor.createContext("/5/query") { solicitud ->
            auth.set(solicitud.requestHeaders.getFirst("Authorization"))
            query.set(solicitud.requestURI.query)
            val body = """{"features":[{"attributes":{"CUT_REG":"13","REGION":"Metropolitana de Santiago","CUT_COM":"13201","COMUNA":"Puente Alto"}}]}""".toByteArray()
            solicitud.responseHeaders.set("Content-Type", "application/json")
            solicitud.sendResponseHeaders(200, body.size.toLong())
            solicitud.responseBody.use { it.write(body) }
        }
        servidor.start()
        try {
            val api = Retrofit.Builder().baseUrl("http://127.0.0.1:${servidor.address.port}/")
                .addConverterFactory(GsonConverterFactory.create()).build().create(UbicacionesApi::class.java)
            val regiones = UbicacionesRepository(api).obtener()
            assertEquals(listOf("Puente Alto"), regiones.single().comunas)
            assertNull(auth.get())
            assertTrue(query.get().contains("returnGeometry=false"))
            assertTrue(query.get().contains("outFields=CUT_REG,REGION,CUT_COM,COMUNA"))
        } finally { servidor.stop(0) }
    }
}
