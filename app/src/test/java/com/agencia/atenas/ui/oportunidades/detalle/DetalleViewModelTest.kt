package com.agencia.atenas.ui.oportunidades.detalle

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.detalle.DetalleViewModel
import com.agencia.atenas.data.oportunidades.*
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
class DetalleViewModelTest : BaseBackendTest() {
    private fun gestionPreparada(): DetalleViewModel = conservar(DetalleViewModel(app)).apply {
        cargar(1)
        cambiar("accion", "Llamada")
        cambiar("resultado", "Contestó")
    }

    /**
     * Qué comprueba: Prueba acciones antes de cargar, intenta registrar una gestión vacía y luego
     * completa acción y resultado.
     * Resultado esperado: Los datos vacíos se rechazan; la gestión válida se guarda sin próxima
     * fecha, recorta espacios y limpia el formulario.
     */
    @Test fun validaYGuardaGestionSinProximaAccion() = runBlocking {
        val vm = conservar(DetalleViewModel(app))
        // Antes de cargar una oportunidad, estas acciones no deben escribir nada.
        vm.registrar()
        vm.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)
        vm.cargar(1)
        vm.registrar()
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        vm.cambiar("accion", " Llamada ")
        vm.cambiar("resultado", " Contestó ")
        vm.cambiar("observaciones", "Demo")
        vm.cambiar("desconocido", "X")
        vm.registrar()
        // La próxima acción es opcional. Guardar recorta espacios y limpia el formulario.
        assertFalse(vm.uiState.value.esError)
        assertEquals("", vm.uiState.value.accion)
        assertEquals("Llamada", gestiones.single().texto("accion"))
        assertTrue(gestiones.single().get("fecha_proxima").isJsonNull)
        assertEquals(1, vm.uiState.value.historial.size)
    }

    /**
     * Qué comprueba: Activa la programación de una tarea sin escribir acción futura ni fecha.
     * Resultado esperado: Se señalan ambos campos obligatorios y no se envía ninguna gestión.
     */
    @Test fun exigeDatosAlProgramarUnaProximaAccion() = runBlocking {
        val vm = gestionPreparada()
        vm.programarProxima(true)
        vm.registrar()
        // Si se activa la programación, deben indicarse tanto acción como fecha.
        assertTrue(vm.uiState.value.errores.keys.containsAll(listOf("fechaProxima", "proximaAccion")))
        assertTrue(gestiones.isEmpty())
    }

    /**
     * Qué comprueba: Completa una tarea futura y desactiva la opción de programarla.
     * Resultado esperado: Se vacían su acción y su fecha para no conservar una tarea oculta.
     */
    @Test fun limpiaLaProgramacionAlDesactivarla() = runBlocking {
        val vm = gestionPreparada()
        vm.programarProxima(true)
        vm.cambiar("proximaAccion", "Enviar propuesta")
        vm.cambiar("fechaProxima", "02/12/2026")
        vm.programarProxima(false)
        // Desactivar evita conservar una tarea oculta en el formulario.
        assertEquals("", vm.uiState.value.fechaProxima)
        assertEquals("", vm.uiState.value.proximaAccion)
    }

    /**
     * Qué comprueba: Completa una gestión con acción futura y fecha visible DD/MM/AAAA.
     * Resultado esperado: Se guarda la fecha en formato ISO y al limpiar el formulario queda
     * desactivada la programación.
     */
    @Test fun guardaGestionConProximaAccion() = runBlocking {
        val vm = gestionPreparada()
        vm.programarProxima(true)
        vm.cambiar("proximaAccion", "Enviar propuesta")
        vm.cambiar("fechaProxima", "02/12/2026")
        vm.registrar()
        // La fecha visible DD/MM/AAAA se convierte al formato ISO del servidor.
        assertEquals("2026-12-02", gestiones.single().texto("fecha_proxima"))
        vm.limpiarFormulario()
        assertFalse(vm.uiState.value.programarProxima)
    }

    /**
     * Qué comprueba: Crea una tarea pendiente, abre su resolución, intenta cambiar la acción y
     * registra el resultado.
     * Resultado esperado: La acción original se protege, no se pisa el borrador y la resolución queda
     * enlazada; tareas resueltas o inexistentes se rechazan.
     */
    @Test fun preparaYResuelvePendienteSinPerderBorrador() = runBlocking {
        // Sembrar una tarea pendiente en el backend simulado, no en MySQL.
        val id = OportunidadRepository().registrar(SeguimientoEntity(
            oportunidadId = 1, responsableId = 1, fechaHora = "2026-01-01",
            accion = "Llamada", resultado = "Contestó", proximaAccion = "Enviar propuesta",
            fechaProxima = "2026-12-02", observaciones = ""))
        val vm = conservar(DetalleViewModel(app))
        vm.cargar(1, id)
        assertEquals(id, vm.uiState.value.pendienteEnResolucionId)
        assertEquals("Enviar propuesta", vm.uiState.value.accion)
        // La acción original queda protegida; otro toque no debe pisar el borrador.
        vm.cambiar("accion", "Otro texto")
        assertEquals("Enviar propuesta", vm.uiState.value.accion)
        vm.prepararResolucion(id)
        assertTrue(vm.uiState.value.mensaje.contains("limpia"))
        vm.cambiar("resultado", "Propuesta enviada")
        vm.registrar()
        // La nueva gestión queda enlazada a la tarea que resuelve.
        assertEquals(2, gestiones.size)
        assertEquals(2, gestiones.first().id("resuelta_por_id"))
        assertNull(vm.uiState.value.pendienteEnResolucionId)
        vm.prepararResolucion(id)
        assertTrue(vm.uiState.value.esError)
        vm.limpiarFormulario()
        vm.prepararResolucion(999)
        assertTrue(vm.uiState.value.mensaje.contains("no está disponible"))
    }

    /**
     * Qué comprueba: Completa una gestión y provoca una excepción de escritura.
     * Resultado esperado: Se informa el fallo, se conserva la acción escrita y el formulario deja de
     * estar ocupado.
     */
    @Test fun conservaGestionSiFallaElGuardado() = runBlocking {
        val vm = gestionPreparada()
        vm.cambiar("accion", "Llamar")
        falloEscritura = IllegalStateException("Error escribiendo")
        vm.registrar()
        assertTrue(vm.uiState.value.esError)
        assertEquals("Llamar", vm.uiState.value.accion)
        assertFalse(vm.uiState.value.ocupado)
    }

    /**
     * Qué comprueba: Realiza un cambio de estado válido y luego simula una respuesta HTTP 409.
     * Resultado esperado: El primer cambio se refleja; el segundo muestra el rechazo y conserva el
     * último estado confirmado.
     */
    @Test fun cambiaEstadoYConservaElAnteriorSiEsRechazado() = runBlocking {
        val vm = gestionPreparada()
        vm.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)
        assertEquals(EstadoOportunidad.CONTACTO_REALIZADO, vm.uiState.value.item!!.estado)
        // HTTP 409 simulado: el servidor rechaza el cambio; la UI no debe inventar éxito.
        codigoEstado = 409
        vm.cambiarEstado(EstadoOportunidad.CERRADO)
        assertEquals("Cambio no permitido", vm.uiState.value.mensaje)
        assertEquals(EstadoOportunidad.CONTACTO_REALIZADO, vm.uiState.value.item!!.estado)
    }

    /**
     * Qué comprueba: Provoca un error de lectura, recupera la conexión y después retira la
     * oportunidad de los datos visibles.
     * Resultado esperado: Se comunica el fallo sin quedar cargando y se retira el detalle si la
     * oportunidad deja de estar disponible.
     */
    @Test fun informaErroresDeCargaYOportunidadNoDisponible() = runBlocking {
        falloLectura = IllegalStateException("No disponible")
        val vm = conservar(DetalleViewModel(app))
        vm.cargar(1)
        assertTrue(vm.uiState.value.esError)
        assertFalse(vm.uiState.value.cargando)
        assertEquals("No disponible", vm.uiState.value.mensaje)
        // Recuperar la conexión, cargar y simular que el registro deja de ser visible.
        falloLectura = null
        vm.cargar(1)
        ops.clear()
        recargar()
        assertNull(vm.uiState.value.item)
        assertTrue(vm.uiState.value.mensaje.contains("no está disponible"))
    }
}
