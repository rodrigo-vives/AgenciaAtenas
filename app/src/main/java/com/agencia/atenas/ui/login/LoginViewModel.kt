package com.agencia.atenas.ui.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agencia.atenas.data.usuarios.UsuarioRepository
import com.agencia.atenas.utils.SesionActual
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * CAMBIO: el formulario conserva sus campos, pero el backend valida las credenciales.
 * AndroidViewModel proporciona Application para obtener la base como en las clases.
 */
class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UsuarioRepository()
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiarUsuario(valor: String) {
        if (!_uiState.value.cargando) {
            _uiState.update { it.copy(usuario = valor, errorUsuario = false, mensajeError = "") }
        }
    }

    fun cambiarPassword(valor: String) {
        if (!_uiState.value.cargando) {
            _uiState.update { it.copy(password = valor, errorPassword = false, mensajeError = "") }
        }
    }

    fun iniciarSesion(onLoginExitoso: () -> Unit) {
        val estado = _uiState.value
        if (estado.cargando) return
        val errorUsuario = estado.usuario.isBlank()
        val errorPassword = estado.password.isBlank()
        _uiState.update { it.copy(errorUsuario = errorUsuario, errorPassword = errorPassword) }
        if (errorUsuario || errorPassword) return

        // La solicitud se ejecuta sin bloquear la interfaz.
        _uiState.update { it.copy(cargando = true, mensajeError = "") }
        viewModelScope.launch {
            try {
                val cuenta = repository.autenticarEnBackend(estado.usuario, estado.password)
                if (cuenta == null) {
                    _uiState.update { it.copy(cargando = false, mensajeError = "Usuario o contraseña incorrectos") }
                } else {
                    // Se guarda identidad/rol, nunca passwordHash ni contraseña, en la sesión.
                    SesionActual.iniciar(cuenta, okhttp3.Credentials.basic(estado.usuario.trim(), estado.password, Charsets.UTF_8))
                    com.agencia.atenas.data.red.DatosRemotos.iniciar()
                    _uiState.value = LoginUiState()
                    onLoginExitoso()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Logcat conserva la causa técnica para depurar; no se registran los campos
                // de usuario/contraseña. En pantalla se mantiene un mensaje breve y comprensible.
                Log.e("LoginViewModel", "Falló el inicio de sesión en el backend", e)
                _uiState.update { it.copy(cargando = false, mensajeError = "No se pudo iniciar sesión. Comprueba que el backend esté encendido.") }
            }
        }
    }
}
