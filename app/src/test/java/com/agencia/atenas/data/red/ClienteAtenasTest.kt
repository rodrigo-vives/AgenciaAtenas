package com.agencia.atenas.data.red

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.red.*
import com.agencia.atenas.utils.SesionActual
import io.mockk.*
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class ClienteAtenasTest : BaseBackendTest() {
    private suspend fun rechaza(operacion: suspend () -> Unit): Exception {
        try { operacion() } catch(e: Exception) { return e }
        throw AssertionError("La operación inválida debió rechazarse")
    }
    /**
     * Qué comprueba: Simula HTTP 401, 403 y 500, una respuesta vacía y otra recibida tras cambiar de
     * sesión.
     * Resultado esperado: El cliente produce errores comprensibles y rechaza datos de una sesión
     * anterior; cerrar sesión retira su identidad.
     */
    @Test fun clienteTraduceErroresHTTPYRechazaRespuestasDeOtraSesion() = runBlocking {
        suspend fun respuesta(codigo:Int,texto:String):Exception = rechaza {
            ClienteAtenas.solicitar<String>{_,_->Response.error(codigo,texto.toResponseBody("application/json".toMediaType()))}
        }
        assertTrue(respuesta(401,"{}").let{it is SesionBackendNoValida})
        assertEquals("Permiso insuficiente",respuesta(403,"""{"mensaje":"Permiso insuficiente"}""").message)
        assertTrue(respuesta(500,"texto sin JSON").message!!.contains("500"))
        assertTrue(rechaza{ClienteAtenas.solicitar<String>{_,_->Response.success(null)}}.message!!.contains("vacía"))
        assertTrue(rechaza{ClienteAtenas.solicitar<String>{_,_->SesionActual.cerrar();Response.success("dato antiguo")}}.message!!.contains("sesión cambió"))
        assertNull(SesionActual.usuarioId)
        assertEquals("",SesionActual.usuario)
    }
}
