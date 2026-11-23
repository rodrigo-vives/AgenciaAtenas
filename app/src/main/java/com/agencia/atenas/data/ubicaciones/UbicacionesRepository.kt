package com.agencia.atenas.data.ubicaciones

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Descarga una vez por proceso y comparte la lista en memoria entre los formularios.
 * No guarda ubicaciones en Room ni modifica el backend. Reintentar fuerza otra consulta.
 */
class UbicacionesRepository(private val api: UbicacionesApi = ClienteUbicaciones.api) {
    private val mutex = Mutex()
    private var guardadas: List<RegionDto>? = null

    suspend fun obtener(forzar: Boolean = false): List<RegionDto> = mutex.withLock {
        if (!forzar) guardadas?.let { return@withLock it }
        val respuesta = api.obtenerRegiones()
        require(respuesta.error == null && !respuesta.exceededTransferLimit) { "El servicio no entregó una lista completa" }
        val filas = requireNotNull(respuesta.features) { "El servicio no entregó ubicaciones" }
        require(filas.isNotEmpty()) { "El servicio devolvió una lista vacía" }
        val atributos = filas.map { fila ->
            val a = requireNotNull(fila.attributes)
            require(!a.codigoRegion.isNullOrBlank() && !a.region.isNullOrBlank() && !a.comuna.isNullOrBlank()) { "Respuesta de ubicaciones incompleta" }
            a
        }
        val regiones = atributos.groupBy { it.codigoRegion!!.trim() }.map { (codigo, comunas) ->
            RegionDto(codigo, comunas.first().region!!.trim(), comunas.map { it.comuna!!.trim() }
                .distinctBy(::claveNombreUbicacion).sortedBy(::claveNombreUbicacion))
        }.sortedBy { it.codigo.toIntOrNull() ?: Int.MAX_VALUE }
        guardadas = regiones
        regiones
    }

    companion object {
        val compartido: UbicacionesRepository by lazy { UbicacionesRepository() }
    }
}
