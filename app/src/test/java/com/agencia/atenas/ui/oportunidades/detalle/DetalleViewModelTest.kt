package com.agencia.atenas.ui.oportunidades.detalle

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.oportunidades.detalle.DetalleViewModel
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.red.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DetalleViewModelTest : BaseBackendTest() {
    @Test fun gestionLibreNoExigeProximaAccionYValidaAntesDeGuardar() = runBlocking {
        val vm = conservar(DetalleViewModel(app)); vm.registrar(); vm.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)
        vm.cargar(1); vm.registrar()
        assertTrue(vm.uiState.value.errores.isNotEmpty())
        vm.cambiar("accion", " Llamada "); vm.cambiar("resultado", " Contestó ")
        vm.cambiar("observaciones", "Demo"); vm.cambiar("desconocido", "X")
        vm.registrar()
        assertFalse(vm.uiState.value.esError)
        assertEquals("", vm.uiState.value.accion)
        assertEquals("Llamada", gestiones.single().texto("accion"))
        assertTrue(gestiones.single().get("fecha_proxima").isJsonNull)
        assertEquals(1, vm.uiState.value.historial.size)
    }

    @Test fun programaDesactivaYLimpiaSinGuardarTareasOcultas() = runBlocking {
        val vm=conservar(DetalleViewModel(app)); vm.cargar(1)
        vm.cambiar("accion","Llamada"); vm.cambiar("resultado","Contestó")
        vm.programarProxima(true); vm.registrar()
        assertTrue(vm.uiState.value.errores.keys.containsAll(listOf("fechaProxima","proximaAccion")))
        vm.cambiar("proximaAccion","Enviar propuesta");vm.cambiar("fechaProxima","02/12/2026")
        vm.programarProxima(false)
        assertEquals("",vm.uiState.value.fechaProxima)
        assertEquals("",vm.uiState.value.proximaAccion)
        vm.programarProxima(true)
        vm.cambiar("proximaAccion","Enviar propuesta");vm.cambiar("fechaProxima","02/12/2026")
        vm.registrar()
        assertEquals("2026-12-02",gestiones.single().texto("fecha_proxima"))
        vm.limpiarFormulario()
        assertFalse(vm.uiState.value.programarProxima)
    }

    @Test fun resolverPendienteEnlazaHistorialYProtegeBorrador() = runBlocking {
        val repo=OportunidadRepository()
        val id=repo.registrar(SeguimientoEntity(oportunidadId=1,responsableId=1,fechaHora="2026-01-01",accion="Llamada",resultado="Contestó",proximaAccion="Enviar propuesta",fechaProxima="2026-12-02",observaciones=""))
        val vm=conservar(DetalleViewModel(app));vm.cargar(1,id)
        assertEquals(id,vm.uiState.value.pendienteEnResolucionId)
        assertEquals("Enviar propuesta",vm.uiState.value.accion)
        vm.cambiar("accion","Otro texto")
        assertEquals("Enviar propuesta",vm.uiState.value.accion)
        vm.prepararResolucion(id)
        assertTrue(vm.uiState.value.mensaje.contains("limpia"))
        vm.cambiar("resultado","Propuesta enviada");vm.registrar()
        assertEquals(2,gestiones.size)
        assertEquals(2,gestiones.first().id("resuelta_por_id"))
        assertNull(vm.uiState.value.pendienteEnResolucionId)
        vm.prepararResolucion(id)
        assertTrue(vm.uiState.value.esError)
        vm.limpiarFormulario();vm.prepararResolucion(999)
        assertTrue(vm.uiState.value.mensaje.contains("no está disponible"))
    }

    @Test fun erroresDeServidorNoBorranLaGestionNiElEstado() = runBlocking {
        val vm=conservar(DetalleViewModel(app));vm.cargar(1)
        vm.cambiar("accion","Llamar");vm.cambiar("resultado","Contestó")
        falloEscritura=IllegalStateException("Error escribiendo");vm.registrar()
        assertTrue(vm.uiState.value.esError)
        assertEquals("Llamar",vm.uiState.value.accion)
        assertFalse(vm.uiState.value.ocupado)
        falloEscritura=null; vm.cambiarEstado(EstadoOportunidad.CONTACTO_REALIZADO)
        assertEquals(EstadoOportunidad.CONTACTO_REALIZADO,vm.uiState.value.item!!.estado)
        codigoEstado=409;vm.cambiarEstado(EstadoOportunidad.CERRADO)
        assertEquals("Cambio no permitido",vm.uiState.value.mensaje)
        assertEquals(EstadoOportunidad.CONTACTO_REALIZADO,vm.uiState.value.item!!.estado)
        ops.clear();recargar()
        assertNull(vm.uiState.value.item)
        assertTrue(vm.uiState.value.mensaje.contains("no está disponible"))
    }

    @Test fun falloDeCargaDejaLaPantallaConErrorRecuperable() = runBlocking {
        falloLectura=IllegalStateException("No disponible")
        val vm=conservar(DetalleViewModel(app));vm.cargar(1)
        assertTrue(vm.uiState.value.esError)
        assertFalse(vm.uiState.value.cargando)
        assertEquals("No disponible",vm.uiState.value.mensaje)
    }
}
