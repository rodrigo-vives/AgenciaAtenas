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

/**
 * Pruebas de lógica: no abren pantallas ni modifican MySQL.
 * BaseBackendTest prepara datos y API simulados antes de CADA @Test y los limpia al terminar.
 * conservar() permite cerrar el ViewModel y sus corrutinas al finalizar la prueba.
 * runBlocking permite llamar funciones suspendidas; no sustituye al backend simulado.
 * assertEquals compara esperado (primero) con obtenido (segundo).
 * assertTrue/False comprueban condiciones; assertNull comprueba ausencia de valor.
 * Cada método se ejecuta por separado con el triángulo verde de Android Studio.
 */
class ListaViewModelTest : BaseBackendTest() {
    private fun aplicarFiltros(vm: ListaViewModel) {
        // Simular los cambios de los controles del formulario de filtros.
        vm.cambiarBusqueda("Feria")
        vm.cambiarFiltroEstado("Evento identificado")
        vm.cambiarPrioridad("Alta")
        vm.cambiarTipo("Feria")
        vm.cambiarUbicacion("Puente Alto")
        vm.cambiarOrganizacion(1)
        vm.cambiarResponsable(1)
        vm.cambiarDesde("01/01/2026")
        vm.cambiarHasta("31/12/2026")
    }

    /**
     * Qué comprueba: Carga la lista y modifica sus controles de búsqueda, fechas, organización y
     * responsable.
     * Resultado esperado: Finaliza la carga, se mantienen los datos recibidos y se reflejan búsqueda
     * y responsable seleccionados.
     */
    @Test fun cargaOportunidadesYActualizaFiltros() = runBlocking {
        val vm = conservar(ListaViewModel(app))
        assertFalse(vm.uiState.value.cargando)
        assertEquals(1, vm.uiState.value.gestiones.size)
        aplicarFiltros(vm)
        assertEquals(1, vm.uiState.value.filtroResponsableId)
        assertEquals("Feria", vm.uiState.value.textoBusqueda)
    }

    /**
     * Qué comprueba: Aplica filtros y pulsa la acción de limpiarlos.
     * Resultado esperado: Se vacían búsqueda y relaciones de filtrado, conservando las oportunidades
     * consultadas.
     */
    @Test fun limpiaFiltrosSinEliminarOportunidades() = runBlocking {
        val vm = conservar(ListaViewModel(app))
        aplicarFiltros(vm)
        vm.limpiarFiltros()
        // Limpiar controles no equivale a borrar registros del servidor.
        assertEquals("", vm.uiState.value.textoBusqueda)
        assertNull(vm.uiState.value.filtroOrganizacionId)
        assertNull(vm.uiState.value.filtroResponsableId)
        assertEquals(1, vm.uiState.value.gestiones.size)
    }

    /**
     * Qué comprueba: Cambia la sesión a ejecutivo e intenta seleccionar otro responsable.
     * Resultado esperado: El ViewModel mantiene vacío ese filtro restringido; esta prueba no
     * sustituye las comprobaciones de permisos del backend.
     */
    @Test fun impideAlEjecutivoFiltrarPorOtroResponsable() = runBlocking {
        val vm = conservar(ListaViewModel(app))
        perfil = perfil.copy(rol = "EJECUTIVO")
        SesionActual.iniciar(perfil.entidad(), "Basic prueba")
        // Cambiar el rol altera los permisos de este filtro.
        vm.cambiarResponsable(2)
        assertNull(vm.uiState.value.filtroResponsableId)
    }
}
