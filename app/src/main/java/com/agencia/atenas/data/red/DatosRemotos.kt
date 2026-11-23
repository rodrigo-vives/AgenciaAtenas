package com.agencia.atenas.data.red

import com.agencia.atenas.data.catalogos.*
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.usuarios.*
import com.agencia.atenas.utils.SesionActual
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import com.google.gson.JsonObject

/** Copia temporal en memoria, nunca en Room. La fuente de verdad es SQL en el backend. */
data class ResumenRemoto(
    val usuarios: List<UsuarioEntity> = emptyList(),
    val organizaciones: List<OrganizacionEntity> = emptyList(),
    val contactos: List<ContactoEntity> = emptyList(),
    val oportunidades: List<OportunidadDetalle> = emptyList(),
    val gestiones: Map<Int, List<JsonObject>> = emptyMap()
)

object DatosRemotos {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private val _datos = MutableStateFlow(ResumenRemoto())
    val datos = _datos.asStateFlow()
    private val _error = MutableStateFlow("")
    val error = _error.asStateFlow()
    private var consulta: Job? = null

    fun iniciar() {
        detener()
        // Refresco compartido: no se crean peticiones periódicas por cada pantalla.
        consulta = scope.launch {
            while (isActive) {
                refrescarSinInterrumpirGuardado()
                delay(15_000)
            }
        }
    }

    fun detener() {
        consulta?.cancel()
        consulta = null
        _datos.value = ResumenRemoto()
        _error.value = ""
    }

    fun reintentar() { scope.launch { refrescarSinInterrumpirGuardado() } }

    suspend fun actualizar(): ResumenRemoto = mutex.withLock {
        val version = SesionActual.version
        try {
            val perfil = ClienteAtenas.autenticarConSesion()
            val esSupervisor = perfil.rol == Roles.SUPERVISOR
            val resumen = coroutineScope {
                val org = async { ClienteAtenas.solicitar { api, auth -> api.organizaciones(auth) }.map { it.organizacion() } }
                val contactos = async { ClienteAtenas.solicitar { api, auth -> api.contactos(auth) }.map { it.contacto() } }
                val ops = async { ClienteAtenas.solicitar { api, auth -> api.oportunidades(auth) } }
                val cuentas = if (esSupervisor) ClienteAtenas.solicitar { api, auth -> api.usuarios(auth) }.map { it.entidad() } else listOf(perfil.entidad())
                val filas = ops.await()
                // Límite para no abrir una conexión por cada oportunidad al mismo tiempo.
                val limite = Semaphore(4)
                val gestiones = filas.map { fila -> async {
                    val id = fila.id("id_oportunidad")
                    id to limite.withPermit { ClienteAtenas.solicitar { api, auth -> api.seguimientos(auth, id) } }
                } }.awaitAll().toMap()
                ResumenRemoto(cuentas, org.await(), contactos.await(),
                    filas.map { it.detalle(cuentas, org.await(), contactos.await()) }.sortedBy { it.fechaInicio }, gestiones)
            }
            check(version == SesionActual.version) { "La sesión cambió" }
            SesionActual.actualizarPerfil(perfil.entidad())
            _datos.value = resumen
            _error.value = ""
            resumen
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) {
            if (version == SesionActual.version) {
                if (e is SesionBackendNoValida) _datos.value = ResumenRemoto()
                _error.value = mensajeConexion(e)
            }
            throw e
        }
    }

    // Un POST ya confirmado no se vuelve a marcar como fallido si solo falla la recarga:
    // evita que el usuario repita el guardado y cree duplicados por un corte de red.
    suspend fun refrescarSinInterrumpirGuardado() {
        try { actualizar() }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { /* El aviso queda publicado en error para todas las pantallas. */ }
    }
}

fun mensajeConexion(e: Exception): String = when (e) {
    is java.io.IOException -> "No se pudo conectar al backend. Comprueba la conexión y pulsa Reintentar."
    else -> e.message ?: "No se pudo actualizar la información del servidor"
}
