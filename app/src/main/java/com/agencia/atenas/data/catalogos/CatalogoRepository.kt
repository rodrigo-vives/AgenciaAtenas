package com.agencia.atenas.data.catalogos

import com.agencia.atenas.data.red.*
import kotlinx.coroutines.flow.map
import com.agencia.atenas.data.usuarios.Roles
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.utils.validacion.validarCorreo
import com.agencia.atenas.utils.validacion.validarSitioWeb
import com.agencia.atenas.utils.validacion.validarTelefono

/**
 * Acceso al backend para organizaciones y contactos. Repite las comprobaciones básicas antes
 * de escribir, aunque el formulario ya haya mostrado sus errores.
 */

// CAMBIO: validación de catálogos también antes de escribir en el servidor.
class CatalogoRepository {

    private fun comprobarSesion() { SesionActual.autorizacion() }
    fun organizaciones() = DatosRemotos.datos.map { it.organizaciones.sortedBy { org -> org.nombre } }
    fun contactos() = DatosRemotos.datos.map { it.contactos.sortedBy { c -> c.nombre } }

    suspend fun obtenerNombre(id: Int, esContacto: Boolean): String {
        val resumen = DatosRemotos.actualizar()
        return requireNotNull(if (esContacto) resumen.contactos.firstOrNull { it.id == id }?.nombre
            else resumen.organizaciones.firstOrNull { it.id == id }?.nombre) { "El registro no existe" }
    }

    // Guarda una organización con nombre obligatorio y datos complementarios opcionales.
    suspend fun guardarOrganizacion(nombre: String,
        tipo: String,
        rubro: String,
        comuna: String = "",
        region: String = "",
        sitioWeb: String = "",
        publicoAsociado: String = "",
        observaciones: String = "") {
        comprobarSesion()
        require(nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }
        require(nombre.length <= 120 && tipo.length <= 120 && rubro.length <= 120) {
            "Máximo 120 caracteres por campo"
        }
        require(comuna.length <= 120 && region.length <= 120 && sitioWeb.length <= 120) { "Máximo 120 caracteres" }
        require(publicoAsociado.length <= 2000 && observaciones.length <= 2000) { "Máximo 2000 caracteres" }
        require(validarSitioWeb(sitioWeb)) { "Sitio web inválido" }
        ClienteAtenas.solicitar { api, auth -> api.crearOrganizacion(auth, mapOf(
            "nombre" to nombre.trim(), "tipo" to tipo.trim(), "rubro" to rubro.trim(),
            "comuna" to comuna.trim(), "region" to region.trim(), "sitio_web" to sitioWeb.trim(),
            "publico_asociado" to publicoAsociado.trim(), "observaciones" to observaciones.trim())) }
        DatosRemotos.refrescarSinInterrumpirGuardado()
    }

    // Valida el contacto y guarda su relación con una organización existente.
    suspend fun guardarContacto(orgId: Int,
        nombre: String,
        cargo: String,
        area: String,
        correo: String,
        telefono: String,
        medio: String) {
        comprobarSesion()
        require(orgId > 0 && nombre.isNotBlank()) {
            "Selecciona organización y nombre"
        }
        require(validarCorreo(correo)) {
            "Correo inválido"
        }
        require(validarTelefono(telefono)) {
            "Teléfono inválido"
        }
        require(listOf(nombre,
                cargo,
                area,
                correo,
                telefono,
                medio).all {
                it.length <= 120
        }) {
            "Máximo 120 caracteres por campo"
        }
        ClienteAtenas.solicitar { api, auth -> api.crearContacto(auth, mapOf(
            "id_organizacion" to orgId, "nombre" to nombre.trim(), "cargo" to cargo.trim(),
            "area" to area.trim(), "correo" to correo.trim(), "telefono" to telefono.trim(), "medio_preferente" to medio.trim())) }
        DatosRemotos.refrescarSinInterrumpirGuardado()
    }
}
