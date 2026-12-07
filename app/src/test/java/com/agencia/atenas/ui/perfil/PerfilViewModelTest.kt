package com.agencia.atenas.ui.perfil

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.utils.SesionActual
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
class PerfilViewModelTest : BaseBackendTest() {
    /**
     * Qué comprueba: Crea el ViewModel de perfil con la sesión de demostración activa.
     * Resultado esperado: Se muestran la cuenta, el número de oportunidades visibles y el fin de la
     * carga.
     */
    @Test fun muestraUsuarioYOportunidadesVisibles() = runBlocking {
        val vm = conservar(PerfilViewModel(app))
        // La cuenta y el contador proceden del resumen simulado del backend.
        assertEquals("admin", vm.uiState.value.usuario!!.usuario)
        assertEquals(1, vm.uiState.value.oportunidadesVisibles)
        assertFalse(vm.uiState.value.cargando)
    }

    /**
     * Qué comprueba: Cambia el nombre recibido del servidor y después elimina las oportunidades del
     * resumen simulado.
     * Resultado esperado: El perfil observa el nuevo nombre y el contador pasa a cero tras recargar.
     */
    @Test fun actualizaPerfilYContadorCuandoCambianLosDatos() = runBlocking {
        val vm = conservar(PerfilViewModel(app))
        perfil = perfil.copy(nombre = "Nombre actualizado")
        recargar() // Publicar una nueva respuesta del servidor simulado.
        assertEquals("Nombre actualizado", vm.uiState.value.usuario!!.nombre)
        ops.clear()
        recargar()
        assertEquals(0, vm.uiState.value.oportunidadesVisibles)
    }

    /**
     * Qué comprueba: Abre el perfil y cierra la sesión.
     * Resultado esperado: Se retira la identidad del usuario y el contador de oportunidades queda en
     * cero.
     */
    @Test fun limpiaPerfilAlCerrarSesion() = runBlocking {
        val vm = conservar(PerfilViewModel(app))
        SesionActual.cerrar()
        // Una sesión cerrada no debe seguir mostrando la identidad anterior.
        assertNull(vm.uiState.value.usuario)
        assertEquals(0, vm.uiState.value.oportunidadesVisibles)
    }
}
