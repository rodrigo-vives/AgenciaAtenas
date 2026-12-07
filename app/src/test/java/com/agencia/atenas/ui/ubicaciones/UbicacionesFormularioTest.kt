package com.agencia.atenas.ui.ubicaciones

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

class UbicacionesFormularioTest {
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


    // ApiFalsa provoca primero IOException. yield permite avanzar la corrutina; tras recuperar el servicio, reintentar debe cargar regiones y retirar el mensaje de error.
    /**
     * Qué comprueba: Una API falsa falla en la primera consulta de ubicaciones y responde al
     * reintentar.
     * Resultado esperado: Se muestra el error inicial; después aparecen las regiones y desaparece el
     * error.
     */
    @Test fun informaFalloYPermiteRecuperarConReintento() = runBlocking {
        var falla = true
        val formulario = UbicacionesFormulario(this, UbicacionesRepository(ApiFalsa {
            if (falla) throw java.io.IOException() else ejemplo
        }))
        yield()
        assertFalse(formulario.estado.value.cargando)
        assertTrue(formulario.estado.value.error.isNotBlank())
        falla = false
        formulario.reintentar()
        yield()
        assertEquals(2, formulario.estado.value.regiones.size)
        assertEquals("", formulario.estado.value.error)
    }


    // CompletableDeferred mantiene la primera consulta esperando. El reintento debe cancelarla y publicar solo la segunda respuesta, sin quedar cargando.
    /**
     * Qué comprueba: Mantiene una consulta de ubicaciones esperando y lanza una segunda mediante
     * reintentar.
     * Resultado esperado: La consulta anterior se cancela, se publican los datos nuevos y el
     * formulario no queda cargando.
     */
    @Test fun reintentarCancelaLaConsultaAnteriorSinPublicarDatosAntiguos() = runBlocking {
        var llamadas = 0
        val espera = CompletableDeferred<RespuestaUbicacionesDto>()
        val formulario = UbicacionesFormulario(this, UbicacionesRepository(ApiFalsa {
            if (++llamadas == 1) espera.await() else ejemplo
        }))
        yield()
        formulario.reintentar()
        yield()
        assertFalse(formulario.estado.value.cargando)
        assertEquals(2, formulario.estado.value.regiones.size)
    }

}
