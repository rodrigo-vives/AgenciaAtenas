package com.agencia.atenas.ui.login

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.ui.login.LoginViewModel
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.data.red.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class LoginViewModelTest : BaseBackendTest() {
    @Test fun loginValidaCredencialesYConservaCamposSiFalla() = runBlocking {
        val vm=conservar(LoginViewModel(app));var navego=false
        vm.iniciarSesion{navego=true}
        assertTrue(vm.uiState.value.errorUsuario)
        assertTrue(vm.uiState.value.errorPassword)
        vm.cambiarUsuario("admin");vm.cambiarPassword("prueba")
        coEvery {ClienteAtenas.autenticar(any(),any())} returns null
        vm.iniciarSesion{navego=true}
        assertFalse(navego)
        assertEquals("Usuario o contraseña incorrectos",vm.uiState.value.mensajeError)
        coEvery {ClienteAtenas.autenticar(any(),any())} throws java.io.IOException("Sin red")
        vm.iniciarSesion{navego=true}
        assertTrue(vm.uiState.value.mensajeError.contains("backend"))
        assertEquals("admin",vm.uiState.value.usuario)
        assertFalse(vm.uiState.value.cargando)
    }


    @Test fun loginExitosoGuardaIdentidadYRetiraPasswordDelFormulario() = runBlocking {
        // Se simula solo el temporizador; las credenciales pasan por UsuarioRepository real.
        mockkObject(DatosRemotos);every{DatosRemotos.iniciar()} just Runs
        val vm=conservar(LoginViewModel(app));vm.cambiarUsuario(" admin ");vm.cambiarPassword("prueba")
        var navego=false;vm.iniciarSesion{navego=true}
        assertTrue(navego)
        assertEquals(1,SesionActual.usuarioId)
        assertTrue(SesionActual.esSupervisor)
        assertEquals("",vm.uiState.value.password)
        assertEquals(okhttp3.Credentials.basic("admin","prueba",Charsets.UTF_8),SesionActual.autorizacion())
        verify(exactly=1){DatosRemotos.iniciar()}
    }
}
