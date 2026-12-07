package com.agencia.atenas.data.catalogos

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.data.catalogos.CatalogoRepository
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.red.*
import com.agencia.atenas.utils.SesionActual
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class CatalogoRepositoryTest : BaseBackendTest() {
    private suspend fun rechaza(operacion: suspend () -> Unit): Exception {
        try { operacion() } catch(e: Exception) { return e }
        throw AssertionError("La operación inválida debió rechazarse")
    }
    /**
     * Qué comprueba: Consulta catálogos y prueba longitudes, formatos, organización de contacto y
     * sesión inválidos.
     * Resultado esperado: Los datos iniciales se leen correctamente y los guardados inválidos se
     * rechazan sin aumentar las listas del servidor simulado.
     */
    @Test fun catalogosRechazanDatosInvalidosSinEnviarAlServidor() = runBlocking {
        val repo=CatalogoRepository()
        assertEquals("Organización demo",repo.obtenerNombre(1,false))
        assertEquals("Contacto demo",repo.obtenerNombre(1,true))
        assertEquals(1,repo.organizaciones().first().size)
        assertEquals(1,repo.contactos().first().size)
        assertTrue(rechaza{repo.guardarOrganizacion("","","")}.message!!.contains("obligatorio"))
        assertTrue(rechaza{repo.guardarOrganizacion("a".repeat(121),"","")}.message!!.contains("120"))
        rechaza{repo.guardarOrganizacion("Org","","",region="a".repeat(121))}
        rechaza{repo.guardarOrganizacion("Org","","",observaciones="a".repeat(2001))}
        rechaza{repo.guardarOrganizacion("Org","","",sitioWeb="sin formato")}
        rechaza{repo.guardarContacto(0,"Persona","","","","","")}
        rechaza{repo.guardarContacto(1,"Persona","","","incorrecto","","")}
        rechaza{repo.guardarContacto(1,"Persona","","","","abc","")}
        rechaza{repo.guardarContacto(1,"Persona","a".repeat(121),"","","","")}
        assertEquals(1,orgs.size);assertEquals(1,contactos.size)
        SesionActual.cerrar()
        assertTrue(rechaza{repo.guardarOrganizacion("Org","","")}.message!!.contains("sesión"))
    }

}
