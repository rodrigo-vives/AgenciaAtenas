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

/**
 * Pruebas de lógica: no abren pantallas ni modifican MySQL.
 * BaseBackendTest prepara datos y API simulados antes de CADA @Test y los limpia al terminar.
 * conservar() permite cerrar el ViewModel y sus corrutinas al finalizar la prueba.
 * runBlocking permite llamar funciones suspendidas; no sustituye al backend simulado.
 * assertEquals compara esperado (primero) con obtenido (segundo).
 * assertTrue/False comprueban condiciones; assertNull comprueba ausencia de valor.
 * Cada método se ejecuta por separado con el triángulo verde de Android Studio.
 */
class LoginViewModelTest : BaseBackendTest() {
    private fun formularioCompleto(): LoginViewModel = conservar(LoginViewModel(app)).apply {
        cambiarUsuario("admin")
        cambiarPassword("prueba")
    }

    /**
     * Qué comprueba: Intenta iniciar sesión sin completar las credenciales.
     * Resultado esperado: Ambos campos muestran error y el callback de navegación no se ejecuta.
     */
    @Test fun rechazaUsuarioYContrasenaVacios() = runBlocking {
        val vm = conservar(LoginViewModel(app))
        var navego = false
        // El callback representa navegar; no hay emulador en esta prueba.
        vm.iniciarSesion { navego = true }
        assertTrue(vm.uiState.value.errorUsuario)
        assertTrue(vm.uiState.value.errorPassword)
        assertFalse(navego)
    }

    /**
     * Qué comprueba: Completa credenciales y simula que la autenticación devuelve null.
     * Resultado esperado: Aparece el mensaje de credenciales incorrectas y no se entra a Inicio.
     */
    @Test fun informaCredencialesIncorrectasSinNavegar() = runBlocking {
        val vm = formularioCompleto()
        // coEvery configura la respuesta de una función suspendida simulada.
        coEvery { ClienteAtenas.autenticar(any(), any()) } returns null
        var navego = false
        vm.iniciarSesion { navego = true }
        assertFalse(navego)
        assertEquals("Usuario o contraseña incorrectos", vm.uiState.value.mensajeError)
    }

    /**
     * Qué comprueba: Simula una IOException durante la autenticación de un formulario completo.
     * Resultado esperado: Se muestra un error de conexión, se conserva el usuario escrito y termina
     * la carga sin navegar.
     */
    @Test fun conservaUsuarioSiFallaLaConexion() = runBlocking {
        val vm = formularioCompleto()
        coEvery { ClienteAtenas.autenticar(any(), any()) } throws java.io.IOException("Sin red")
        vm.iniciarSesion { fail("No debe navegar si falla la conexión") }
        // Mostrar error y finalizar carga sin borrar lo escrito.
        assertTrue(vm.uiState.value.mensajeError.contains("backend"))
        assertEquals("admin", vm.uiState.value.usuario)
        assertFalse(vm.uiState.value.cargando)
    }

    /**
     * Qué comprueba: Autentica una cuenta válida, incluyendo espacios alrededor del usuario.
     * Resultado esperado: Se guarda su identidad y autorización Basic, se limpia la contraseña del
     * formulario, se navega y se inicia una vez la actualización de datos.
     */
    @Test fun iniciaSesionLimpiaContrasenaYActualizaDatos() = runBlocking {
        // Evitar el temporizador real; el resto del flujo usa UsuarioRepository real.
        mockkObject(DatosRemotos)
        every { DatosRemotos.iniciar() } just Runs
        val vm = formularioCompleto()
        vm.cambiarUsuario(" admin ")
        var navego = false
        vm.iniciarSesion { navego = true }
        assertTrue(navego)
        assertEquals(1, SesionActual.usuarioId)
        assertTrue(SesionActual.esSupervisor)
        assertEquals("", vm.uiState.value.password)
        assertEquals(okhttp3.Credentials.basic("admin", "prueba", Charsets.UTF_8), SesionActual.autorizacion())
        // verify comprueba que se pidió actualizar datos exactamente una vez.
        verify(exactly = 1) { DatosRemotos.iniciar() }
    }
}
