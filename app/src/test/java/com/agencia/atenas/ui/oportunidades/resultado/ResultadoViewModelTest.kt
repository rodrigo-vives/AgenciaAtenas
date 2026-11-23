package com.agencia.atenas.ui.oportunidades.resultado

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.resultado.ResultadoViewModel
import com.agencia.atenas.data.red.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ResultadoViewModelTest : BaseBackendTest() {
    @Test fun resultadoValidaIndicadoresYReiniciaSoloTrasConfirmacion() = runBlocking {
        val vm = conservar(ResultadoViewModel(app)); vm.guardar(1)
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        mapOf("fechaRealizacion" to "01/01/2020", "asistentes" to "0", "contactosGenerados" to "5",
            "interesados" to "2", "inscripciones" to "1", "evaluacion" to "Buen resultado",
            "observaciones" to "Observación", "aprendizajes" to "Aprendizaje", "inexistente" to "X").forEach(vm::cambiar)
        falloEscritura = IllegalStateException("Error guardando"); vm.guardar(1)
        assertTrue(vm.uiState.value.esError)
        assertEquals("0", vm.uiState.value.asistentes)
        falloEscritura = null; vm.guardar(1)
        assertFalse(vm.uiState.value.guardando)
        assertEquals("", vm.uiState.value.evaluacion)
        assertTrue(vm.uiState.value.mensaje.contains("guardado"))
        assertEquals(0, gestiones.last().id("asistentes"))
        assertEquals("ACTIVACION_REALIZADA", ops.single().texto("estado"))
    }
}
