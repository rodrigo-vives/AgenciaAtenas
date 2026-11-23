package com.agencia.atenas.ui.catalogos

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.catalogos.CatalogoViewModel
import com.agencia.atenas.data.red.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class CatalogoViewModelTest : BaseBackendTest() {
    @Test fun catalogoValidaGuardaOrganizacionYContacto() = runBlocking {
        val vm = conservar(CatalogoViewModel(app))
        vm.guardar(false)
        assertTrue(vm.uiState.value.errores.containsKey("nombre"))
        mapOf("nombre" to " Nueva org ", "tipo" to "Fundación", "rubro" to "Salud",
            "comuna" to "Santiago", "region" to "Valparaíso", "sitioWeb" to "https://example.invalid",
            "publicoAsociado" to "Familias", "observaciones" to "Demo", "inexistente" to "X").forEach(vm::cambiar)
        assertEquals("", vm.uiState.value.comuna)
        vm.cambiar("comuna", "Valparaíso"); vm.guardar(false)
        assertEquals("Nueva org", orgs.last().texto("nombre"))
        assertEquals("", vm.uiState.value.nombre)
        assertTrue(vm.uiState.value.mensaje.contains("guardado"))
        mapOf("organizacion" to "no-numero", "nombre" to "Persona", "cargo" to "Jefa", "area" to "Ventas",
            "correo" to "persona@example.invalid", "telefono" to "", "medio" to "Correo").forEach(vm::cambiar)
        vm.guardar(true)
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        vm.cambiar("organizacion", "1"); vm.guardar(true)
        assertEquals("Persona", contactos.last().texto("nombre"))
        assertEquals(1, contactos.last().id("id_organizacion"))
    }


    @Test fun catalogoErrorConservaCamposParaReintentar() = runBlocking {
        val vm = conservar(CatalogoViewModel(app)); vm.cambiar("nombre", "Borrador")
        falloEscritura = IllegalStateException("Sin conexión")
        vm.guardar(false)
        assertTrue(vm.uiState.value.esError)
        assertEquals("Borrador", vm.uiState.value.nombre)
        assertFalse(vm.uiState.value.guardando)
        falloEscritura = null; vm.guardar(false)
        assertFalse(vm.uiState.value.esError)
        assertEquals(2, orgs.size)
    }

}
