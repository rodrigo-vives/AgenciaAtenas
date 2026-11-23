package com.agencia.atenas.data.usuarios

import com.agencia.atenas.data.red.*
import com.agencia.atenas.utils.SesionActual
import kotlinx.coroutines.flow.map

/** El servidor valida la contraseña; los IDs utilizados son siempre los de SQL. */
class UsuarioRepository {
    suspend fun autenticarEnBackend(login: String, password: String): UsuarioEntity? {
        val perfil = ClienteAtenas.autenticar(login.trim(), password) ?: return null
        if (perfil.id <= 0 || perfil.activo != 1 || perfil.rol !in listOf(Roles.EJECUTIVO, Roles.SUPERVISOR)) return null
        return perfil.entidad()
    }
    fun observarCuentaActual() = DatosRemotos.datos.map { resumen -> resumen.usuarios.firstOrNull { it.id == SesionActual.usuarioId } }
    fun ejecutivos() = DatosRemotos.datos.map { resumen -> resumen.usuarios.filter { it.activo && it.rol == Roles.EJECUTIVO }.sortedBy { it.usuario } }
}
