package com.agencia.atenas.data.red

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.red.*
import com.agencia.atenas.utils.SesionActual
import io.mockk.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class DatosRemotosTest : BaseBackendTest() {
    private suspend fun rechaza(operacion: suspend () -> Unit): Exception {
        try { operacion() } catch(e: Exception) { return e }
        throw AssertionError("La operación inválida debió rechazarse")
    }
    /**
     * Qué comprueba: Confirma una asignación pero provoca un fallo en la recarga posterior; luego
     * recupera la lectura.
     * Resultado esperado: La asignación no se repite, se informa del refresco fallido y al reintentar
     * se muestran los datos confirmados.
     */
    @Test fun actualizacionFallidaNoDuplicaUnaEscrituraConfirmada() = runBlocking {
        val repo=OportunidadRepository()
        falloLectura=java.io.IOException("Red caída")
        repo.asignar(1,2)
        assertEquals(2,ops.single().id("id_responsable"))
        assertTrue(DatosRemotos.error.value.contains("Reintentar"))
        assertEquals(1,DatosRemotos.datos.value.oportunidades.size)
        falloLectura=null;recargar()
        assertEquals("",DatosRemotos.error.value)
        assertEquals(2,DatosRemotos.datos.value.oportunidades.single().responsableId)
        coVerify(exactly=1){api.asignar(any(),1,any())}
    }


    /**
     * Qué comprueba: Carga datos con rol ejecutivo y después simula que su sesión deja de ser válida.
     * Resultado esperado: No consulta el listado restringido de usuarios; al invalidarse la sesión se
     * retiran oportunidades y se comunica el problema.
     */
    @Test fun sesionInvalidaRetiraDatosYCuentaEjecutivaNoConsultaUsuarios() = runBlocking {
        perfil=perfil.copy(rol="EJECUTIVO")
        SesionActual.iniciar(perfil.entidad(),"Basic prueba")
        clearMocks(api,answers=false,recordedCalls=true)
        recargar()
        assertEquals(1,DatosRemotos.datos.value.usuarios.size)
        coVerify(exactly=0){api.usuarios(any())}
        coEvery{ClienteAtenas.autenticarConSesion()} throws SesionBackendNoValida()
        rechaza{recargar()}
        assertTrue(DatosRemotos.datos.value.oportunidades.isEmpty())
        assertTrue(DatosRemotos.error.value.contains("sesión"))
        assertEquals("No se pudo actualizar la información del servidor",mensajeConexion(Exception()))
    }

}
