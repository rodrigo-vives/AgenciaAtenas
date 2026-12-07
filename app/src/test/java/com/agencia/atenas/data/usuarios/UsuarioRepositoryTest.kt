package com.agencia.atenas.data.usuarios

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.red.*
import com.agencia.atenas.data.usuarios.UsuarioRepository
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class UsuarioRepositoryTest : BaseBackendTest() {
    private suspend fun rechaza(operacion: suspend () -> Unit): Exception {
        try { operacion() } catch(e: Exception) { return e }
        throw AssertionError("La operación inválida debió rechazarse")
    }
    /**
     * Qué comprueba: Autentica un usuario válido y simula perfiles con ID inválido, cuenta inactiva,
     * rol desconocido o credenciales incorrectas.
     * Resultado esperado: Solo se acepta una identidad válida y el listado de ejecutivos contiene las
     * cuentas esperadas.
     */
    @Test fun usuarioSoloAceptaIdentidadActivaConRolConocido() = runBlocking {
        val repo=UsuarioRepository()
        assertEquals("admin",repo.autenticarEnBackend(" admin ","prueba")!!.usuario)
        for(invalido in listOf(perfil.copy(id=0),perfil.copy(activo=0),perfil.copy(rol="OTRO"))) {
            coEvery{ClienteAtenas.autenticar(any(),any())} returns invalido
            assertNull(repo.autenticarEnBackend("admin","prueba"))
        }
        coEvery{ClienteAtenas.autenticar(any(),any())} returns null
        assertNull(repo.autenticarEnBackend("admin","incorrecta"))
        assertEquals(listOf(2),repo.ejecutivos().first().map{it.id})
    }

}
