package com.agencia.atenas.utils

import com.agencia.atenas.data.usuarios.Roles
import com.agencia.atenas.data.usuarios.UsuarioEntity

/**
 * La sesión sigue siendo temporal: cerrar el proceso exige iniciar sesión otra vez.
 * CAMBIO: conserva el id y rol de la fila autenticada; no persiste credenciales en disco.
 * El backend comprueba las credenciales y el rol en cada petición.
 */
object SesionActual {
    @Volatile var usuarioId: Int? = null
        private set
    @Volatile var usuario: String = ""
        private set
    @Volatile var rol: String = ""
        private set

    val esSupervisor: Boolean get() = rol == Roles.SUPERVISOR

    @Volatile private var cabecera: String? = null
    @Volatile var version: Long = 0
        private set

    fun autorizacion(): String = checkNotNull(cabecera) { "Inicia sesión nuevamente" }

    fun iniciar(cuenta: UsuarioEntity, autorizacion: String? = null) {
        version++
        cabecera = autorizacion
        usuarioId = cuenta.id
        usuario = cuenta.usuario
        rol = cuenta.rol
    }

    fun actualizarPerfil(cuenta: UsuarioEntity) {
        if (cuenta.id == usuarioId) {
            usuario = cuenta.usuario
            rol = cuenta.rol
        }
    }

    fun cerrar() {
        version++
        cabecera = null
        com.agencia.atenas.data.red.DatosRemotos.detener()
        usuarioId = null
        usuario = ""
        rol = ""
    }
}
