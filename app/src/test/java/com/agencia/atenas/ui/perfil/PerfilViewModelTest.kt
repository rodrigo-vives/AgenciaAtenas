package com.agencia.atenas.ui.perfil

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.utils.SesionActual
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PerfilViewModelTest : BaseBackendTest() {
    @Test fun perfilReflejaLosCambiosDeCuentaOportunidadesYCierreDeSesion()=runBlocking {
        val vm=conservar(PerfilViewModel(app))
        assertEquals("admin",vm.uiState.value.usuario!!.usuario)
        assertEquals(1,vm.uiState.value.oportunidadesVisibles)
        assertFalse(vm.uiState.value.cargando)
        perfil=perfil.copy(nombre="Nombre actualizado")
        recargar()
        assertEquals("Nombre actualizado",vm.uiState.value.usuario!!.nombre)
        ops.clear();recargar()
        assertEquals(0,vm.uiState.value.oportunidadesVisibles)
        SesionActual.cerrar()
        assertNull(vm.uiState.value.usuario)
        assertEquals(0,vm.uiState.value.oportunidadesVisibles)
    }
}
