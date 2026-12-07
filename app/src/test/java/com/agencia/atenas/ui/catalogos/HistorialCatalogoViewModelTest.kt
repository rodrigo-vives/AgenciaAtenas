package com.agencia.atenas.ui.catalogos

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.catalogos.HistorialCatalogoViewModel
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
class HistorialCatalogoViewModelTest : BaseBackendTest() {
    /**
     * Qué comprueba: Solicita el historial del contacto de demostración con ID 1.
     * Resultado esperado: El estado contiene su nombre y la oportunidad relacionada.
     */
    @Test fun cargaHistorialDelContacto() = runBlocking {
        val vm = conservar(HistorialCatalogoViewModel(app))
        // true pide el historial de contacto con ID 1.
        vm.cargar(1, true)
        assertEquals("Contacto demo", vm.uiState.value.nombre)
        assertEquals(1, vm.uiState.value.eventos.size)
    }

    /**
     * Qué comprueba: Solicita el historial de la organización de demostración.
     * Resultado esperado: Aparece el nombre correspondiente y el indicador de carga se desactiva.
     */
    @Test fun cargaHistorialDeLaOrganizacion() = runBlocking {
        val vm = conservar(HistorialCatalogoViewModel(app))
        // false pide organización; comprobamos que la carga termina.
        vm.cargar(1, false)
        assertEquals("Organización demo", vm.uiState.value.nombre)
        assertFalse(vm.uiState.value.cargando)
    }

    /**
     * Qué comprueba: Carga un historial válido y después solicita un ID inexistente.
     * Resultado esperado: Se informa que el registro no existe y se retiran los eventos anteriores.
     */
    @Test fun informaCuandoElRegistroNoExiste() = runBlocking {
        val vm = conservar(HistorialCatalogoViewModel(app))
        // Primero cargar datos existentes: el error posterior debe retirar esos eventos.
        vm.cargar(1, false)
        vm.cargar(999, false)
        assertEquals("El registro no existe", vm.uiState.value.mensaje)
        assertTrue(vm.uiState.value.eventos.isEmpty())
    }
}
