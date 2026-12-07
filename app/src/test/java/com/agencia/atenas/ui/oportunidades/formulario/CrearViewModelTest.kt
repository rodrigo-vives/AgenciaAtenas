package com.agencia.atenas.ui.oportunidades.formulario

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.formulario.CrearViewModel
import com.agencia.atenas.data.red.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/**
 * Cada @Test prepara su propio ViewModel y utiliza BaseBackendTest para simular el servidor.
 * Las listas ops/gestiones representan respuestas de prueba, no tablas reales de MySQL.
 * runBlocking permite ejecutar llamadas suspendidas. conservar() libera el ViewModel al terminar.
 * assertEquals recibe esperado y obtenido; assertTrue/False verifican condiciones.
 * Preparar -> actuar -> comprobar: el nombre de cada método describe el caso que se demuestra.
 */
class CrearViewModelTest : BaseBackendTest() {
    /**
     * Qué comprueba: Intenta guardar una oportunidad nueva sin completar sus campos obligatorios.
     * Resultado esperado: Se muestran errores y no se añade una oportunidad al servidor simulado.
     */
    @Test fun rechazaFormularioInvalidoSinEnviarDatos() = runBlocking {
        val vm = conservar(CrearViewModel(app))
        vm.guardar()
        // Con campos obligatorios vacíos aparecen errores y no se crea otro registro.
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        assertEquals(1, ops.size)
    }

    /**
     * Qué comprueba: Carga una oportunidad, modifica nombre y descripción e intenta cargar otra vez
     * el mismo ID.
     * Resultado esperado: La fecha se presenta en formato visible y la segunda carga no pisa la
     * edición del nombre.
     */
    @Test fun cargaOportunidadYConservaCambiosDelBorrador() = runBlocking {
        val vm = conservar(CrearViewModel(app))
        vm.cargar(1)
        assertEquals("Feria demo", vm.uiState.value.nombreOportunidad)
        assertEquals("01/12/2026", vm.uiState.value.fechaInicio)
        // Volver a cargar el mismo ID no debe sobrescribir lo que se está editando.
        vm.cambiarNombre(" Feria editada ")
        vm.cambiarDescripcion(" Nueva descripción ")
        vm.cargar(1)
        assertEquals(" Feria editada ", vm.uiState.value.nombreOportunidad)
    }

    /**
     * Qué comprueba: Edita nombre y descripción con espacios al principio y al final.
     * Resultado esperado: Se actualiza el mismo ID y los textos enviados se guardan recortados.
     */
    @Test fun guardaEdicionEliminandoEspaciosSobrantes() = runBlocking {
        val vm = conservar(CrearViewModel(app))
        vm.cargar(1)
        vm.cambiarNombre(" Feria editada ")
        vm.cambiarDescripcion(" Nueva descripción ")
        vm.guardar()
        // Se actualiza el ID existente; trim retira espacios de los extremos.
        assertEquals(1, vm.uiState.value.guardadoId)
        assertEquals("Feria editada", ops.single().texto("nombre_oportunidad"))
        assertEquals("Nueva descripción", ops.single().texto("descripcion"))
    }

    /**
     * Qué comprueba: Intenta elegir contacto sin organización, selecciona relaciones válidas y
     * completa los campos de una oportunidad.
     * Resultado esperado: Se respetan las relaciones, se convierten fecha y cantidad al formato del
     * backend y cambiar de organización limpia el contacto anterior.
     */
    @Test fun relacionaCatalogosYEnviaLosCamposDelFormulario() = runBlocking {
        val vm = conservar(CrearViewModel(app))
        // ID 0 prepara una oportunidad nueva; no se edita una existente.
        vm.cargar(0)
        vm.elegirContacto(contactos.single().contacto())
        assertNull(vm.uiState.value.contactoId)
        vm.elegirOrganizacion(orgs.single().organizacion())
        vm.elegirContacto(contactos.single().contacto())
        assertEquals(1, vm.uiState.value.contactoId)
        // Completar los campos como lo haría el formulario; el ViewModel convierte fechas y cantidades.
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
        // Revisar el cuerpo enviado y que cambiar la organización retire el contacto anterior.
        val guardado = ops.last()
        assertEquals(25, guardado.numero("cantidad_asistentes_estimada"))
        assertEquals("2026-12-01", guardado.texto("fecha_inicio"))
        assertEquals("Vecinos", guardado.texto("publico_objetivo"))
        vm.elegirOrganizacion(orgs.single().organizacion())
        assertNull(vm.uiState.value.contactoId)
        assertEquals("", vm.uiState.value.correoContacto)
    }


    /**
     * Qué comprueba: Simula primero un fallo al cargar y después un fallo al guardar una edición.
     * Resultado esperado: Se comunican ambos errores; el guardado fallido conserva el borrador y no
     * marca un ID como guardado.
     */
    @Test fun informaErroresDeCargaYConservaBorradorAlGuardar() = runBlocking {
        val fallido = conservar(CrearViewModel(app))
        falloLectura = IllegalStateException("Sin conexión")
        fallido.cargar(1)
        assertEquals("Sin conexión", fallido.uiState.value.mensaje)
        // Restablecer lectura para poder preparar el caso de fallo de escritura.
        falloLectura = null
        val vm = conservar(CrearViewModel(app))
        vm.cargar(1)
        vm.cambiarNombre("Borrador")
        falloEscritura = IllegalStateException("Servidor ocupado")
        vm.guardar()
        assertFalse(vm.uiState.value.guardando)
        assertNull(vm.uiState.value.guardadoId)
        assertEquals("Borrador", vm.uiState.value.nombreOportunidad)
        assertEquals("Servidor ocupado", vm.uiState.value.mensaje)
    }
}
