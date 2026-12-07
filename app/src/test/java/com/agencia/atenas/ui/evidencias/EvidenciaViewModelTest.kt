package com.agencia.atenas.ui.evidencias

import com.agencia.atenas.apoyo.BaseBackendTest
import androidx.lifecycle.SavedStateHandle
import com.agencia.atenas.data.evidencias.EvidenciaRepository
import com.agencia.atenas.ui.evidencias.EvidenciaViewModel
import io.mockk.*
import org.junit.Assert.*
import org.junit.Test

class EvidenciaViewModelTest : BaseBackendTest() {
    private fun simularArchivos(): MutableList<String> {
        mockkConstructor(EvidenciaRepository::class)
        val fotos=mutableListOf<String>()
        coEvery{anyConstructed<EvidenciaRepository>().listar(any())} answers{fotos.toList()}
        coEvery{anyConstructed<EvidenciaRepository>().preparar(any())} returns "/prueba/captura.pending"
        coEvery{anyConstructed<EvidenciaRepository>().finalizar(any(),any(),any())} answers {
            if(thirdArg<Boolean>()) fotos+="/prueba/captura.jpg"
            Unit
        }
        return fotos
    }
    // Simula archivos: preparar abre una captura, otra preparación se rechaza y terminar confirma una sola foto. SavedStateHandle conserva la captura pendiente; tras confirmar debe quedar limpio.
    /**
     * Qué comprueba: Prepara una fotografía con archivos simulados, intenta abrir otra captura y
     * confirma la primera.
     * Resultado esperado: Se bloquea la captura duplicada, se publica una sola foto y se limpia la
     * ruta pendiente, incluso si se repite terminar.
     */
    @Test fun viewModelCoordinaCapturaYEvitaDuplicarla() {
        val fotos=simularArchivos();val guardado=SavedStateHandle()
        val vm=conservar(EvidenciaViewModel(app,guardado));vm.cargar(1)
        var ruta="";vm.preparar(1){ruta=it}
        assertEquals("/prueba/captura.pending",ruta)
        assertEquals(1,guardado.get<Int>("oportunidadCaptura"))
        vm.preparar(1){fail("No debe abrir otra cámara")}
        assertTrue(vm.estado.value.esError)
        assertTrue(vm.estado.value.mensaje.contains("pendiente"))
        vm.terminar(true)
        assertEquals(fotos,vm.estado.value.fotos)
        assertEquals("Fotografía guardada",vm.estado.value.mensaje)
        assertFalse(vm.estado.value.ocupado)
        assertNull(guardado.get<String>("rutaCaptura"))
        vm.terminar(true)
        assertEquals(1,fotos.size)
    }


    // Prueba cancelación, cámara no disponible y error del repositorio. Cada salida debe comunicar lo ocurrido y retirar el estado ocupado y la ruta pendiente.
    /**
     * Qué comprueba: Simula cancelación, cámara no disponible y un error al finalizar en el
     * repositorio.
     * Resultado esperado: Cada caso informa lo ocurrido sin dejar el estado ocupado ni una captura
     * pendiente.
     */
    @Test fun viewModelCancelaYLimpiaElEstadoInclusoSiFallaLaCamara() {
        simularArchivos();val guardado=SavedStateHandle()
        val vm=conservar(EvidenciaViewModel(app,guardado))
        vm.preparar(1){};vm.terminar(false)
        assertTrue(vm.estado.value.mensaje.contains("cancelada"))
        assertTrue(vm.estado.value.fotos.isEmpty())
        vm.preparar(1){};vm.terminar(false,"Cámara no disponible")
        assertEquals("Cámara no disponible",vm.estado.value.mensaje)
        assertTrue(vm.estado.value.esError)
        coEvery{anyConstructed<EvidenciaRepository>().finalizar(any(),any(),any())} throws IllegalStateException("Sin permiso")
        vm.preparar(1){};vm.terminar(true)
        assertEquals("Sin permiso",vm.estado.value.mensaje)
        assertNull(guardado.get<String>("rutaCaptura"))
        assertFalse(vm.estado.value.ocupado)
    }
}
