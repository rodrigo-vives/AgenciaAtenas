package com.agencia.atenas.ui.oportunidades.resultado

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.resultado.ResultadoViewModel
import com.agencia.atenas.data.red.*
import kotlinx.coroutines.runBlocking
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
class ResultadoViewModelTest : BaseBackendTest() {
    private fun resultadoValido(): ResultadoViewModel = conservar(ResultadoViewModel(app)).apply {
        mapOf("fechaRealizacion" to "01/01/2020", "asistentes" to "0", "contactosGenerados" to "5",
            "interesados" to "2", "inscripciones" to "1", "evaluacion" to "Buen resultado",
            "observaciones" to "Observación", "aprendizajes" to "Aprendizaje", "inexistente" to "X").forEach(::cambiar)
    }

    /**
     * Qué comprueba: Solicita guardar una activación sin completar el resultado obligatorio.
     * Resultado esperado: Aparecen errores y no se añade un registro de activación.
     */
    @Test fun rechazaResultadoIncompleto() = runBlocking {
        val vm = conservar(ResultadoViewModel(app))
        vm.guardar(1)
        // No se registra una activación si faltan sus datos obligatorios.
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        assertTrue(gestiones.isEmpty())
    }

    /**
     * Qué comprueba: Completa un resultado válido y simula un fallo al enviarlo.
     * Resultado esperado: Se mantiene la evaluación y la cantidad cero escrita para poder reintentar.
     */
    @Test fun conservaBorradorSiFallaElGuardado() = runBlocking {
        val vm = resultadoValido()
        falloEscritura = IllegalStateException("Error guardando")
        vm.guardar(1)
        assertTrue(vm.uiState.value.esError)
        assertEquals("0", vm.uiState.value.asistentes)
        assertEquals("Buen resultado", vm.uiState.value.evaluacion)
    }

    /**
     * Qué comprueba: Guarda un resultado válido que incluye cero asistentes.
     * Resultado esperado: El cero se conserva, la oportunidad pasa a activación realizada y el
     * formulario se limpia tras confirmar el guardado.
     */
    @Test fun guardaIndicadoresLimpiaFormularioYActualizaEstado() = runBlocking {
        val vm = resultadoValido()
        vm.guardar(1)
        // Cero es un dato válido; no debe convertirse en ausencia de información.
        assertEquals(0, gestiones.last().id("asistentes"))
        assertEquals("ACTIVACION_REALIZADA", ops.single().texto("estado"))
        // La limpieza ocurre después de confirmar el guardado.
        assertFalse(vm.uiState.value.guardando)
        assertEquals("", vm.uiState.value.evaluacion)
        assertTrue(vm.uiState.value.mensaje.contains("guardado"))
    }
}
