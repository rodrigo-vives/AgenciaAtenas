package com.agencia.atenas.ui.oportunidades.lista

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.lista.ListaViewModel
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.data.red.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class ListaViewModelTest : BaseBackendTest() {
    @Test fun listaAplicaYRestableceFiltrosYRespetaRol() = runBlocking {
        val vm=conservar(ListaViewModel(app))
        assertFalse(vm.uiState.value.cargando)
        assertEquals(1,vm.uiState.value.gestiones.size)
        vm.cambiarBusqueda("Feria"); vm.cambiarFiltroEstado("Evento identificado")
        vm.cambiarPrioridad("Alta");vm.cambiarTipo("Feria");vm.cambiarUbicacion("Puente Alto")
        vm.cambiarOrganizacion(1);vm.cambiarResponsable(1)
        vm.cambiarDesde("01/01/2026");vm.cambiarHasta("31/12/2026")
        assertEquals(1,vm.uiState.value.filtroResponsableId)
        assertEquals("Feria",vm.uiState.value.textoBusqueda)
        vm.limpiarFiltros()
        assertEquals("",vm.uiState.value.textoBusqueda)
        assertNull(vm.uiState.value.filtroOrganizacionId)
        assertNull(vm.uiState.value.filtroResponsableId)
        perfil=perfil.copy(rol="EJECUTIVO");SesionActual.iniciar(perfil.entidad(),"Basic prueba")
        vm.cambiarResponsable(2)
        assertNull(vm.uiState.value.filtroResponsableId)
    }

}
