package com.agencia.atenas.ui.inicio

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.inicio.InicioViewModel
import com.agencia.atenas.data.red.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class InicioViewModelTest : BaseBackendTest() {
    @Test fun resumenYAsignacionSeActualizanConLosDatos() = runBlocking {
        val inicio=conservar(InicioViewModel(app))
        val ejecutivos=launch(start=CoroutineStart.UNDISPATCHED){inicio.ejecutivos.collect{}}
        assertEquals(1,inicio.uiState.value.oportunidades.size)
        assertEquals(1,inicio.uiState.value.sinSeguimiento.size)
        assertEquals(2,inicio.ejecutivos.value.single().id)
        inicio.asignar(1,2)
        assertEquals(2,inicio.uiState.value.oportunidades.single().responsableId)
        assertEquals("Responsable actualizado",inicio.uiState.value.mensaje)
        falloEscritura=IllegalStateException("Sin permiso");inicio.asignar(1,1)
        assertTrue(inicio.uiState.value.esError)
        assertFalse(inicio.uiState.value.ocupado)
        assertEquals("Sin permiso",inicio.uiState.value.mensaje)
        ejecutivos.cancel()
    }

}
