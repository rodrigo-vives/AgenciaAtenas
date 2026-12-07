package com.agencia.atenas.data.oportunidades

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.red.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class OportunidadRepositoryTest : BaseBackendTest() {
    private suspend fun rechaza(operacion: suspend () -> Unit): Exception {
        try { operacion() } catch(e: Exception) { return e }
        throw AssertionError("La operación inválida debió rechazarse")
    }
    /**
     * Qué comprueba: Registra una acción automática, una gestión con pendiente y su resolución;
     * consulta historiales y cierra la oportunidad.
     * Resultado esperado: Las acciones automáticas no cuentan como seguimiento comercial, los
     * historiales conservan vínculos y la resolución o el cierre retiran pendientes según las reglas.
     */
    @Test fun historialRecordatoriosYResolucionesConservanRelaciones() = runBlocking {
        val repo=OportunidadRepository()
        fun gestion(accion:String,proxima:String="",fecha:String="") = SeguimientoEntity(
            oportunidadId=1,responsableId=1,fechaHora="2026-01-01",accion=accion,resultado="Hecho",
            proximaAccion=proxima,fechaProxima=fecha,observaciones="Observación")
        repo.registrar(gestion("Cambio de estado"))
        assertEquals(1,repo.sinSeguimiento().first().size)
        val pendiente=repo.registrar(gestion("Llamada","Enviar propuesta","2026-12-02"))
        assertTrue(repo.sinSeguimiento().first().isEmpty())
        assertEquals("Enviar propuesta",repo.recordatorios().first().single().proximaAccion)
        assertEquals(2,repo.historialContacto(1).first().size)
        assertEquals(2,repo.historialOrganizacion(1).first().size)
        assertTrue(repo.historialContacto(999).first().isEmpty())
        repo.registrar(gestion("Enviar propuesta"),pendiente)
        assertTrue(repo.recordatorios().first().isEmpty())
        assertEquals("Hecho",repo.seguimientos(1).first().first{it.seguimiento.id==pendiente}.resultadoResolucion)
        rechaza{repo.registrar(gestion(""))}
        repo.cambiarEstado(1,EstadoOportunidad.CERRADO)
        assertTrue(repo.sinSeguimiento().first().isEmpty())
        assertTrue(repo.recordatorios().first().isEmpty())
    }

}
