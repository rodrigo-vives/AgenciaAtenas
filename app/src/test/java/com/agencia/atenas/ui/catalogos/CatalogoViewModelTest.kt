package com.agencia.atenas.ui.catalogos

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.catalogos.CatalogoViewModel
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
class CatalogoViewModelTest : BaseBackendTest() {
    // Preparación compartida: devuelve un ViewModel nuevo, sin reutilizar otro test.
    private fun organizacionValida(): CatalogoViewModel {
        val vm = conservar(CatalogoViewModel(app))
        mapOf("nombre" to " Nueva org ", "tipo" to "Fundación", "rubro" to "Salud",
            "region" to "Valparaíso", "comuna" to "Valparaíso", "sitioWeb" to "https://example.invalid",
            "publicoAsociado" to "Familias", "observaciones" to "Demo", "inexistente" to "X").forEach(vm::cambiar)
        return vm
    }

    /**
     * Qué comprueba: Intenta guardar una organización con el formulario vacío.
     * Resultado esperado: Se marca el nombre obligatorio y la lista del servidor simulado no crece.
     */
    @Test fun rechazaOrganizacionSinNombre() = runBlocking {
        // Preparar: formulario vacío. Actuar: guardar(false) significa organización.
        val vm = conservar(CatalogoViewModel(app))
        vm.guardar(false)
        // Comprobar: aparece error en nombre y no se añade ningún registro.
        assertTrue(vm.uiState.value.errores.containsKey("nombre"))
        assertEquals(1, orgs.size)
    }

    /**
     * Qué comprueba: Completa una organización válida y solicita guardarla.
     * Resultado esperado: Se guarda el nombre sin espacios sobrantes, se limpia el formulario y se
     * informa el éxito.
     */
    @Test fun guardaOrganizacionYLimpiaFormulario() = runBlocking {
        // Preparar datos válidos y guardar en la API simulada.
        val vm = organizacionValida()
        vm.guardar(false)
        // Comprobar recorte de espacios, limpieza y confirmación visual.
        assertEquals("Nueva org", orgs.last().texto("nombre"))
        assertEquals("", vm.uiState.value.nombre)
        assertTrue(vm.uiState.value.mensaje.contains("guardado"))
    }

    /**
     * Qué comprueba: Escribe una comuna y después selecciona otra región.
     * Resultado esperado: La comuna se vacía para evitar guardar una combinación de ubicación
     * incorrecta.
     */
    @Test fun limpiaComunaAlCambiarRegion() {
        val vm = conservar(CatalogoViewModel(app))
        vm.cambiar("comuna", "Santiago")
        // Actuar: una comuna de la región anterior no debe mantenerse seleccionada.
        vm.cambiar("region", "Valparaíso")
        assertEquals("", vm.uiState.value.comuna)
    }

    /**
     * Qué comprueba: Completa un contacto con una organización que no se puede convertir a ID.
     * Resultado esperado: Se muestran errores y no se crea el contacto.
     */
    @Test fun rechazaContactoSinOrganizacionValida() = runBlocking {
        val vm = conservar(CatalogoViewModel(app))
        vm.cambiar("nombre", "Persona")
        vm.cambiar("organizacion", "no-numero")
        // guardar(true) significa contacto. Su organización es obligatoria.
        vm.guardar(true)
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        assertEquals(1, contactos.size)
    }

    /**
     * Qué comprueba: Completa los datos de un contacto y elige la organización con ID 1.
     * Resultado esperado: El contacto se guarda con su nombre y con el ID correcto de la
     * organización.
     */
    @Test fun guardaContactoAsociadoAOrganizacion() = runBlocking {
        val vm = conservar(CatalogoViewModel(app))
        mapOf("organizacion" to "1", "nombre" to "Persona", "cargo" to "Jefa", "area" to "Ventas",
            "correo" to "persona@example.invalid", "telefono" to "", "medio" to "Correo").forEach(vm::cambiar)
        vm.guardar(true)
        // Comprobar tanto el nombre como la relación por ID, no solo el mensaje.
        assertEquals("Persona", contactos.last().texto("nombre"))
        assertEquals(1, contactos.last().id("id_organizacion"))
    }

    /**
     * Qué comprueba: Provoca un fallo de escritura y luego recupera el servidor simulado.
     * Resultado esperado: El primer intento conserva el borrador y termina la carga; el reintento
     * guarda correctamente.
     */
    @Test fun conservaBorradorYPermiteReintentarTrasError() = runBlocking {
        val vm = conservar(CatalogoViewModel(app))
        vm.cambiar("nombre", "Borrador")
        // Simular fallo del servidor: no se apaga internet ni se cambia MySQL.
        falloEscritura = IllegalStateException("Sin conexión")
        vm.guardar(false)
        assertTrue(vm.uiState.value.esError)
        assertEquals("Borrador", vm.uiState.value.nombre)
        assertFalse(vm.uiState.value.guardando)
        // Recuperar el servidor y reintentar: ahora debe confirmar el guardado.
        falloEscritura = null
        vm.guardar(false)
        assertFalse(vm.uiState.value.esError)
        assertEquals(2, orgs.size)
    }
}
