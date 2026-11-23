package com.agencia.atenas.ui.catalogos

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.catalogos.HistorialCatalogoViewModel
import com.agencia.atenas.data.red.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class HistorialCatalogoViewModelTest : BaseBackendTest() {
    @Test fun historialConsultaAmbosCatalogosYComunicaErrores() = runBlocking {
        val vm=conservar(HistorialCatalogoViewModel(app))
        vm.cargar(1,true)
        assertEquals("Contacto demo",vm.uiState.value.nombre)
        assertEquals(1,vm.uiState.value.eventos.size)
        vm.cargar(1,false)
        assertEquals("Organización demo",vm.uiState.value.nombre)
        assertFalse(vm.uiState.value.cargando)
        vm.cargar(999,false)
        assertEquals("El registro no existe",vm.uiState.value.mensaje)
        assertTrue(vm.uiState.value.eventos.isEmpty())
    }

}
