package com.agencia.atenas.data.oportunidades

import com.agencia.atenas.data.red.*
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.utils.validacion.*
import com.agencia.atenas.ui.oportunidades.resultado.ResultadoUiState
import kotlinx.coroutines.flow.*

/** Todas las escrituras viajan a la API. La UI conserva sus DTO y callbacks existentes.
 * La API vuelve a validar el rol y la oportunidad: ocultar botones no concede permisos.
 */
class OportunidadRepository {
    fun observar(): Flow<List<OportunidadDetalle>> = DatosRemotos.datos.map { it.oportunidades }

    suspend fun obtener(id: Int): OportunidadDetalle {
        // Consulta puntual: una oportunidad reasignada no puede abrirse desde una pantalla antigua.
        ClienteAtenas.solicitar { api, auth -> api.oportunidad(auth, id) }
        return requireNotNull(DatosRemotos.actualizar().oportunidades.firstOrNull { it.id == id }) { "La oportunidad no está disponible" }
    }

    suspend fun guardar(item: GestionOportunidadEntity, contactoId: Int?): Int {
        val cuerpo = cuerpoOportunidad(item, contactoId)
        val respuesta = if (item.id == 0) ClienteAtenas.solicitar { api, auth -> api.crearOportunidad(auth, cuerpo) }
            else ClienteAtenas.solicitar { api, auth -> api.editarOportunidad(auth, item.id, cuerpo) }
        val id = checkNotNull(respuesta["id_oportunidad"])
        DatosRemotos.refrescarSinInterrumpirGuardado()
        return id
    }

    suspend fun cambiarEstado(id: Int, estado: EstadoOportunidad) {
        ClienteAtenas.solicitar { api, auth -> api.estado(auth, id, mapOf("estado" to estado.name)) }
        DatosRemotos.refrescarSinInterrumpirGuardado()
    }

    suspend fun asignar(id: Int, responsableId: Int) {
        ClienteAtenas.solicitar { api, auth -> api.asignar(auth, id, mapOf("id_responsable" to responsableId)) }
        DatosRemotos.refrescarSinInterrumpirGuardado()
    }

    fun seguimientos(id: Int): Flow<List<SeguimientoDetalle>> = DatosRemotos.datos.map {
        historialRemoto(it.gestiones[id].orEmpty(), it.usuarios)
    }

    fun resultados(id: Int): Flow<List<ResultadoActivacionDetalle>> = DatosRemotos.datos.map {
        resultadosRemotos(it.gestiones[id].orEmpty(), it.usuarios)
    }

    fun sinSeguimiento(): Flow<List<OportunidadDetalle>> = DatosRemotos.datos.map { resumen ->
        resumen.oportunidades.filter { op ->
            op.estado !in finales && resumen.gestiones[op.id].orEmpty().none {
                it.texto("accion") !in listOf("Cambio de estado", "Asignación")
            }
        }
    }

    fun recordatorios(): Flow<List<RecordatorioSeguimiento>> = DatosRemotos.datos.map { resumen ->
        resumen.oportunidades.filter { it.estado !in finales }.flatMap { op ->
            resumen.gestiones[op.id].orEmpty().map { it.seguimiento() }.filter {
                it.resueltaPorId == null && it.proximaAccion.isNotBlank() && it.fechaProxima.isNotBlank()
            }.map { s -> RecordatorioSeguimiento(s.id, op.id, op.nombreOportunidad,
                op.responsableId, op.responsable, s.proximaAccion, s.fechaProxima) }
        }.sortedWith(compareBy({ it.fechaProxima }, { it.seguimientoId }))
    }

    // Usa el contacto histórico de cada gestión, no el contacto principal actual.
    fun historialContacto(id: Int): Flow<List<HistorialContactoItem>> = historial { _, s -> s.contactoId == id }
    fun historialOrganizacion(id: Int): Flow<List<HistorialContactoItem>> = historial { op, _ -> op.organizacionId == id }
    private fun historial(incluir: (OportunidadDetalle, SeguimientoEntity) -> Boolean): Flow<List<HistorialContactoItem>> =
        DatosRemotos.datos.map { resumen -> resumen.oportunidades.flatMap { op ->
            resumen.gestiones[op.id].orEmpty().map { it.seguimiento() }.filter { incluir(op, it) }.map { s ->
                HistorialContactoItem(s, op.nombreOportunidad, nombreAutor(s.responsableId, resumen.usuarios))
            }
        }.sortedByDescending { it.seguimiento.id } }

    suspend fun registrar(item: SeguimientoEntity, pendienteId: Int? = null): Int {
        val errores = validarSeguimiento(item.accion, item.resultado, item.proximaAccion,
            Fechas.visible(item.fechaProxima), item.observaciones)
        require(errores.isEmpty()) { errores.values.firstOrNull().orEmpty() }
        val respuesta = ClienteAtenas.solicitar { api, auth -> api.registrar(auth, item.oportunidadId, mapOf(
            "tipo_registro" to "GESTION", "accion" to item.accion.trim(), "resultado" to item.resultado.trim(),
            "observaciones" to item.observaciones.trim(), "proxima_accion" to item.proximaAccion.trim(),
            "fecha_proxima" to item.fechaProxima.ifBlank { null }, "pendiente_id" to pendienteId)) }
        DatosRemotos.refrescarSinInterrumpirGuardado()
        return checkNotNull(respuesta["id_seguimiento"])
    }

    suspend fun guardarResultado(id: Int, estado: ResultadoUiState) {
        val errores = validarResultado(estado)
        require(errores.isEmpty()) { errores.values.firstOrNull().orEmpty() }
        ClienteAtenas.solicitar { api, auth -> api.registrar(auth, id, mapOf(
            "tipo_registro" to "ACTIVACION", "resultado" to estado.evaluacion.trim(),
            "observaciones" to estado.observaciones.trim(), "fecha_realizacion" to Fechas.aIso(estado.fechaRealizacion),
            "asistentes" to estado.asistentes.trim().toIntOrNull(), "contactos_generados" to estado.contactosGenerados.trim().toIntOrNull(),
            "interesados" to estado.interesados.trim().toIntOrNull(), "inscripciones" to estado.inscripciones.trim().toIntOrNull(),
            "aprendizajes" to estado.aprendizajes.trim())) }
        // El servidor registra el resultado y cambia a realizada dentro de la misma transacción.
        DatosRemotos.refrescarSinInterrumpirGuardado()
    }

    private val finales = setOf(EstadoOportunidad.DESCARTADO, EstadoOportunidad.ACTIVACION_REALIZADA, EstadoOportunidad.CERRADO)
}
