package com.agencia.atenas.ui.inicio

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.inicio.InicioViewModel
import com.agencia.atenas.data.red.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas de lógica: no abren pantallas ni modifican MySQL.
 * BaseBackendTest prepara datos y API simulados antes de CADA @Test y los limpia al terminar.
 * conservar() permite cerrar el ViewModel y sus corrutinas al finalizar la prueba.
 * runBlocking permite llamar funciones suspendidas; no sustituye al backend simulado.
 * assertEquals compara esperado (primero) con obtenido (segundo).
 * assertTrue/False comprueban condiciones; assertNull comprueba ausencia de valor.
 * Cada método se ejecuta por separado con el triángulo verde de Android Studio.
 */
class InicioViewModelTest : BaseBackendTest() {
    /**
     * Qué comprueba: Crea InicioViewModel y activa la observación del flujo de ejecutivos.
     * Resultado esperado: Se muestran la oportunidad, el pendiente de seguimiento y el ejecutivo
     * esperado; el observador se cancela al terminar.
     */
    @Test fun muestraResumenYEjecutivosDisponibles() = runBlocking {
        val inicio = conservar(InicioViewModel(app))
        // collect activa el flujo compartido; UNDISPATCHED inicia su lectura inmediatamente.
        val observador = launch(start = CoroutineStart.UNDISPATCHED) { inicio.ejecutivos.collect {} }
        try {
            assertEquals(1, inicio.uiState.value.oportunidades.size)
            assertEquals(1, inicio.uiState.value.sinSeguimiento.size)
            assertEquals(2, inicio.ejecutivos.value.single().id)
        } finally {
            // El flujo es continuo: cancelarlo evita dejar esta prueba esperando.
            observador.cancel()
        }
    }

    /**
     * Qué comprueba: Asigna la oportunidad 1 al usuario 2 mediante InicioViewModel.
     * Resultado esperado: El estado refleja el nuevo responsable y el mensaje de confirmación.
     */
    @Test fun asignaResponsableYActualizaLaOportunidad() = runBlocking {
        val inicio = conservar(InicioViewModel(app))
        // Actuar: oportunidad 1 pasa al usuario 2.
        inicio.asignar(1, 2)
        assertEquals(2, inicio.uiState.value.oportunidades.single().responsableId)
        assertEquals("Responsable actualizado", inicio.uiState.value.mensaje)
    }

    /**
     * Qué comprueba: Configura una excepción de permiso al intentar asignar un responsable.
     * Resultado esperado: Se muestra el error del servidor simulado y se libera el indicador ocupado.
     */
    @Test fun informaErrorSiFallaLaAsignacion() = runBlocking {
        val inicio = conservar(InicioViewModel(app))
        // Preparar una denegación simulada y ejecutar la asignación.
        falloEscritura = IllegalStateException("Sin permiso")
        inicio.asignar(1, 2)
        assertTrue(inicio.uiState.value.esError)
        assertFalse(inicio.uiState.value.ocupado)
        assertEquals("Sin permiso", inicio.uiState.value.mensaje)
    }
}
