package com.agencia.atenas.ui.oportunidades.formulario

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.formulario.CrearViewModel
import com.agencia.atenas.data.red.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class CrearViewModelTest : BaseBackendTest() {
    @Test fun crearValidaAntesDeEnviarYConservaLaEdicion() = runBlocking {
        val vm = conservar(CrearViewModel(app))
        vm.guardar()
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        assertEquals(1, ops.size)
        vm.cargar(1)
        assertEquals("Feria demo", vm.uiState.value.nombreOportunidad)
        assertEquals("01/12/2026", vm.uiState.value.fechaInicio)
        vm.cambiarNombre(" Feria editada ")
        vm.cambiarDescripcion(" Nueva descripción ")
        vm.cargar(1)
        assertEquals(" Feria editada ", vm.uiState.value.nombreOportunidad)
        vm.guardar()
        assertEquals(1, vm.uiState.value.guardadoId)
        assertEquals("Feria editada", ops.single().texto("nombre_oportunidad"))
        assertEquals("Nueva descripción", ops.single().texto("descripcion"))
    }


    @Test fun crearRelacionaCatalogosYEnviaTodosLosCampos() = runBlocking {
        val vm = conservar(CrearViewModel(app))
        vm.cargar(0)
        vm.elegirContacto(contactos.single().contacto())
        assertNull(vm.uiState.value.contactoId)
        vm.elegirOrganizacion(orgs.single().organizacion())
        vm.elegirContacto(contactos.single().contacto())
        assertEquals(1, vm.uiState.value.contactoId)
        val valores = linkedMapOf(
            "nombreOportunidad" to "Nueva feria", "tipoOportunidad" to "Feria",
            "descripcion" to "Descripción nueva", "historialObservaciones" to "Observación nueva",
            "fuenteInformacion" to "Correo", "fechaDeteccion" to "01/01/2026",
            "responsable" to "Etiqueta", "prioridad" to "Alta", "potencialComercial" to "Alto",
            "fechaInicio" to "01/12/2026", "fechaTermino" to "02/12/2026", "horario" to "09:00 a 18:00",
            "ubicacionGeneral" to "Centro", "region" to "Metropolitana", "comuna" to "Puente Alto",
            "publicoEsperado" to "Familias", "publicoObjetivo" to "Vecinos", "cantidadAsistentes" to "25",
            "condicionesParticipacion" to "Libre", "requisitos" to "Registro", "espaciosDisponibles" to "Módulo",
            "costosReferenciales" to "0", "nombreOrganizacion" to "Etiqueta org", "tipoOrganizacion" to "Fundación",
            "rubroOrganizacion" to "Educación", "nombreContacto" to "Etiqueta contacto", "cargoContacto" to "Jefa",
            "areaContacto" to "Eventos", "correoContacto" to "demo@example.invalid", "telefonoContacto" to "",
            "medioContactoPreferente" to "Correo")
        valores.forEach(vm::cambiar)
        vm.cambiar("inexistente", "no cambia")
        assertTrue(vm.validarFormulario())
        vm.guardar()
        assertEquals(2, vm.uiState.value.guardadoId)
        val guardado = ops.last()
        assertEquals(25, guardado.numero("cantidad_asistentes_estimada"))
        assertEquals("2026-12-01", guardado.texto("fecha_inicio"))
        assertEquals("Vecinos", guardado.texto("publico_objetivo"))
        vm.elegirOrganizacion(orgs.single().organizacion())
        assertNull(vm.uiState.value.contactoId)
        assertEquals("", vm.uiState.value.correoContacto)
    }


    @Test fun crearFalloDeCargaYGuardadoNoPierdeBorrador() = runBlocking {
        val fallido = conservar(CrearViewModel(app))
        falloLectura = IllegalStateException("Sin conexión")
        fallido.cargar(1)
        assertEquals("Sin conexión", fallido.uiState.value.mensaje)
        falloLectura = null
        val vm = conservar(CrearViewModel(app))
        vm.cargar(1); vm.cambiarNombre("Borrador")
        falloEscritura = IllegalStateException("Servidor ocupado")
        vm.guardar()
        assertFalse(vm.uiState.value.guardando)
        assertNull(vm.uiState.value.guardadoId)
        assertEquals("Borrador", vm.uiState.value.nombreOportunidad)
        assertEquals("Servidor ocupado", vm.uiState.value.mensaje)
    }

}
