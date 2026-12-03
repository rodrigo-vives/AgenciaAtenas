package com.agencia.atenas.data.red

import com.google.gson.JsonObject
import com.agencia.atenas.data.catalogos.*
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.usuarios.UsuarioEntity

// SQL devuelve null en campos opcionales; los formularios existentes trabajan con texto vacío.
internal fun JsonObject.texto(clave: String): String = get(clave)?.takeUnless { it.isJsonNull }?.asString.orEmpty()
internal fun JsonObject.numero(clave: String): Int? = get(clave)?.takeUnless { it.isJsonNull }?.asLong?.let {
    require(it in Int.MIN_VALUE..Int.MAX_VALUE) { "Identificador o cantidad fuera del rango de la app" }
    it.toInt()
}
internal fun JsonObject.id(clave: String): Int = requireNotNull(numero(clave)) { "Falta $clave en la respuesta" }

fun PerfilRemoto.entidad() = UsuarioEntity(id = id, usuario = usuario, nombre = nombre,
    passwordHash = "", rol = rol, activo = activo == 1)

fun JsonObject.organizacion() = OrganizacionEntity(
    id = id("id_organizacion"),
    nombre = texto("nombre"),
    tipo = texto("tipo"),
    rubro = texto("rubro"),
    comuna = texto("comuna"),
    region = texto("region"),
    sitioWeb = texto("sitio_web"),
    publicoAsociado = texto("publico_asociado"),
    observaciones = texto("observaciones"),
)

fun JsonObject.contacto() = ContactoEntity(
    id = id("id_contacto"),
    organizacionId = id("id_organizacion"),
    nombre = texto("nombre"),
    cargo = texto("cargo"),
    area = texto("area"),
    correo = texto("correo"),
    telefono = texto("telefono"),
    medio = texto("medio_preferente"),
)

fun JsonObject.oportunidad() = GestionOportunidadEntity(
    id = id("id_oportunidad"),
    nombreOportunidad = texto("nombre_oportunidad"),
    tipoOportunidad = texto("tipo_oportunidad"),
    descripcion = texto("descripcion"),
    fuenteInformacion = texto("fuente_informacion"),
    fechaDeteccion = texto("fecha_deteccion"),
    prioridad = texto("prioridad"),
    potencialComercial = texto("potencial_comercial"),
    fechaInicio = texto("fecha_inicio"),
    fechaTermino = texto("fecha_termino"),
    horario = texto("horario"),
    comuna = texto("comuna"),
    region = texto("region"),
    publicoEsperado = texto("publico_esperado"),
    cantidadAsistentes = numero("cantidad_asistentes_estimada"),
    condicionesParticipacion = texto("condiciones_participacion"),
    costosReferenciales = texto("costos_referenciales"),
    estado = EstadoOportunidad.valueOf(texto("estado")),
    historialObservaciones = texto("historial_observaciones"),
    ubicacionGeneral = texto("ubicacion_general"),
    publicoObjetivo = texto("publico_objetivo"),
    requisitos = texto("requisitos"),
    espaciosDisponibles = texto("espacios_disponibles"),
    fechaUltimaActualizacion = texto("fecha_ultima_actualizacion"),
    responsableId = id("id_responsable"),
    organizacionId = numero("id_organizacion"),
)

fun JsonObject.seguimiento() = SeguimientoEntity(
    id = id("id_seguimiento"),
    oportunidadId = id("id_oportunidad"),
    responsableId = id("id_autor"),
    fechaHora = texto("fecha_hora"),
    accion = texto("accion"),
    resultado = texto("resultado"),
    proximaAccion = texto("proxima_accion"),
    fechaProxima = texto("fecha_proxima"),
    observaciones = texto("observaciones"),
    resueltaPorId = numero("resuelta_por_id"),
    contactoId = numero("id_contacto"),
)

/** La unión se arma con las listas de la misma respuesta de actualización, sin IDs locales. */
fun JsonObject.detalle(usuarios: List<UsuarioEntity>, organizaciones: List<OrganizacionEntity>, contactos: List<ContactoEntity>): OportunidadDetalle {
    val o = oportunidad()
    val contactoId = numero("id_contacto_principal")
    val org = organizaciones.firstOrNull { it.id == o.organizacionId }
    val c = contactos.firstOrNull { it.id == contactoId }
    return OportunidadDetalle(o, nombreAutor(o.responsableId, usuarios), contactoId,
        org?.nombre.orEmpty(), org?.tipo.orEmpty(), org?.rubro.orEmpty(), c?.nombre.orEmpty(),
        c?.cargo.orEmpty(), c?.area.orEmpty(), c?.correo.orEmpty(), c?.telefono.orEmpty(), c?.medio.orEmpty())
}

fun nombreAutor(id: Int, usuarios: List<UsuarioEntity>): String =
    usuarios.firstOrNull { it.id == id }?.usuario ?: "Usuario #$id"

fun historialRemoto(filas: List<JsonObject>, usuarios: List<UsuarioEntity>): List<SeguimientoDetalle> {
    val registros = filas.map {
        val registro = it.seguimiento()
        // Las asignaciones antiguas guardan IDs. Solo traducimos su presentación;
        // el registro original del servidor conserva sus datos históricos.
        val cambio = if (registro.accion == "Asignación")
            Regex("""\s*(\d+)\s*→\s*(\d+)\s*""").matchEntire(registro.resultado) else null
        if (cambio == null) registro else {
            val anterior = cambio.groupValues[1].toIntOrNull()
            val nuevo = cambio.groupValues[2].toIntOrNull()
            if (anterior == null || nuevo == null) registro else registro.copy(
                resultado = "${nombreAutor(anterior, usuarios)} → ${nombreAutor(nuevo, usuarios)}")
        }
    }
    return registros.sortedByDescending { it.id }.map { s ->
        val resolucion = registros.firstOrNull { it.id == s.resueltaPorId }
        SeguimientoDetalle(s, nombreAutor(s.responsableId, usuarios), resolucion?.fechaHora,
            resolucion?.resultado, resolucion?.let { nombreAutor(it.responsableId, usuarios) })
    }
}

fun resultadosRemotos(filas: List<JsonObject>, usuarios: List<UsuarioEntity>): List<ResultadoActivacionDetalle> =
    filas.filter { it.texto("tipo_registro") == "ACTIVACION" }.sortedByDescending { it.id("id_seguimiento") }.map { j ->
        ResultadoActivacionDetalle(ResultadoActivacionEntity(j.id("id_seguimiento"), j.texto("fecha_realizacion"),
            j.numero("asistentes"), j.numero("contactos_generados"), j.numero("interesados"),
            j.numero("inscripciones"), j.texto("aprendizajes")), j.id("id_oportunidad"), j.texto("resultado"),
            j.texto("observaciones"), nombreAutor(j.id("id_autor"), usuarios), j.texto("fecha_hora"))
    }

/** Solo envía campos editables; autor, estado e IDs los controla el servidor. */
fun cuerpoOportunidad(o: GestionOportunidadEntity, contactoId: Int?): Map<String, Any?> = mapOf(
    "nombre_oportunidad" to o.nombreOportunidad,
    "tipo_oportunidad" to o.tipoOportunidad,
    "descripcion" to o.descripcion,
    "fuente_informacion" to o.fuenteInformacion,
    "fecha_deteccion" to o.fechaDeteccion,
    "prioridad" to o.prioridad,
    "potencial_comercial" to o.potencialComercial,
    "fecha_inicio" to o.fechaInicio,
    "fecha_termino" to o.fechaTermino,
    "horario" to o.horario,
    "comuna" to o.comuna,
    "region" to o.region,
    "publico_esperado" to o.publicoEsperado,
    "cantidad_asistentes_estimada" to o.cantidadAsistentes,
    "condiciones_participacion" to o.condicionesParticipacion,
    "costos_referenciales" to o.costosReferenciales,
    "historial_observaciones" to o.historialObservaciones,
    "ubicacion_general" to o.ubicacionGeneral,
    "publico_objetivo" to o.publicoObjetivo,
    "requisitos" to o.requisitos,
    "espacios_disponibles" to o.espaciosDisponibles,
    "id_organizacion" to o.organizacionId,
    "id_contacto_principal" to contactoId
)
