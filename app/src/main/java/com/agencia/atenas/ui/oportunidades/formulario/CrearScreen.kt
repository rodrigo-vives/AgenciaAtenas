package com.agencia.atenas.ui.oportunidades.formulario

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.ui.ubicaciones.SelectoresUbicacion
import com.agencia.atenas.ui.componentes.Campo
import com.agencia.atenas.ui.componentes.*
import com.agencia.atenas.ui.componentes.Selector
import com.agencia.atenas.ui.theme.relleno
import com.agencia.atenas.ui.theme.BotonGeneral

/*
* Recorrido al escribir:
* Campo recibe estado.valor(clave). Su onValueChange termina llamando a viewModel.cambiar().
* El ViewModel publica otra instancia de CrearUiState y Compose observa ese cambio.
* La pantalla no modifica directamente las propiedades del estado ni llama al DAO.
* Los callbacks onVolver/onGuardado los define Navegacion; aquí solo se invocan.
*/


/**
* Muestra el formulario que empezamos juntos. Recibe el id para distinguir creación y edición.
* La pantalla envía eventos al ViewModel; no escribe directamente en la base de datos.
*/

@Composable
fun CrearScreen(id: Int = 0,
onVolver: () -> Unit = {
},
onGuardado: (Int) -> Unit = {
},
viewModel: CrearViewModel = viewModel()) {
    // La consulta entrega un StateFlow. collectAsStateWithLifecycle lo convierte en estado observable
    // para Compose y recoge sus valores mientras el ciclo de vida está activo. Así un cambio en Room
    // puede actualizar la pantalla sin consultar manualmente después de cada guardado.
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val ubicaciones by viewModel.ubicaciones.estado.collectAsStateWithLifecycle()
    val organizaciones by viewModel.organizaciones.collectAsStateWithLifecycle()
    val contactos by viewModel.contactos.collectAsStateWithLifecycle()
    // Este efecto se ejecuta al entrar en la composición y cuando cambia id; no en cada recomposición.
    // La consulta se inicia desde aquí para no repetirla simplemente al escribir en un campo.
    LaunchedEffect(id) {
        viewModel.cargar(id)
    }

    // CAMBIO: navegar solo cuando Room confirma el guardado; si falla se conserva el formulario.
    // guardadoId comienza en null. El ViewModel lo completa después de guardar correctamente.
    // El efecto detecta ese cambio y llama a onGuardado con el id, manteniendo la navegación fuera
    // del ViewModel. Si Room falla, el id sigue en null y no se abandona el formulario.
    LaunchedEffect(estado.guardadoId) {
        estado.guardadoId?.let(onGuardado)
    }
    PaginaMarca(if (id == 0) "Nueva oportunidad" else "Editar oportunidad", onVolver,
    accion = {
        Button(colors = BotonGeneral.relleno(), onClick = { viewModel.guardar() },
        enabled = !estado.guardando && !estado.cargando && (id == 0 || estado.id > 0),
        modifier = Modifier.fillMaxWidth()) {
            Text(if (estado.guardando) "Guardando…" else "Guardar oportunidad")
        }
    }) {
        if (estado.cargando) CircularProgressIndicator()
        else if (id > 0 && estado.id == 0) Text(estado.mensaje.ifBlank { "No se pudo abrir la oportunidad" })
        else {
            Text("Los campos con * son obligatorios. Los demás pueden quedar sin información.")
            val obligatorios = setOf("nombreOportunidad", "tipoOportunidad", "fechaInicio", "comuna", "region", "publicoEsperado", "fechaDeteccion")
            // Cada clave aparece una vez. Agrupar no elimina campos ni cambia la validación.
            val grupos = listOf(
            "Datos de la oportunidad" to listOf("nombreOportunidad", "tipoOportunidad", "descripcion", "fuenteInformacion", "fechaDeteccion", "potencialComercial"),
            "Datos del evento" to listOf("fechaInicio", "fechaTermino", "horario", "ubicacionGeneral", "comuna", "region", "publicoEsperado", "publicoObjetivo", "cantidadAsistentes"),
            "Participación y observaciones" to listOf("condicionesParticipacion", "requisitos", "espaciosDisponibles", "costosReferenciales", "historialObservaciones")
            )
            grupos.forEachIndexed { indice, (titulo, claves) ->
                TarjetaSeccion(titulo) {
                    claves.forEach { clave ->
                        val campo = camposFormulario.first { it.clave == clave }
                        val etiqueta = campo.etiqueta + if (clave in obligatorios) " *" else ""
                        if (clave == "comuna") {
                            SelectoresUbicacion(ubicaciones, estado.region, estado.comuna,
                                estado.errores["region"], estado.errores["comuna"], obligatorios = true,
                                enabled = !estado.guardando,
                                onRegion = { viewModel.cambiar("region", it) },
                                onComuna = { viewModel.cambiar("comuna", it) },
                                onReintentar = viewModel.ubicaciones::reintentar)
                        } else if (clave == "region") { /* Ya se muestra junto a comuna. */ }
                        else if (clave.startsWith("fecha")) CampoFecha(etiqueta, estado.valor(clave), estado.errores[clave], !estado.guardando) { viewModel.cambiar(clave, it) }
                        else Campo(etiqueta, estado.valor(clave), estado.errores[clave], !estado.guardando) { viewModel.cambiar(clave, it) }
                    }
                    if (indice == 0) {
                        Text("Responsable: ${estado.responsable}")
                        Selector("Prioridad *", estado.prioridad, listOf("Alta", "Media", "Baja"), !estado.guardando) { viewModel.cambiar("prioridad", it) }
                    }
                }
            }
            TarjetaSeccion("Organización y contacto") {
                Text("Organización: ${estado.nombreOrganizacion.ifBlank { "Sin información" }}")
                Selector("Elegir organización",
                "Seleccionar",
                organizaciones.map {
                    "${it.id}: ${it.nombre}"
                },
                enabled = !estado.guardando) { elegido ->
                    organizaciones.firstOrNull {
                        "${it.id}: ${it.nombre}" == elegido
                    }
                    ?.let(viewModel::elegirOrganizacion)
                }
                Text("Registra organizaciones y contactos desde Inicio antes de abrir este formulario.")
                // Cada organización se identifica por su clave, aunque dos tengan igual nombre.
                // El filtro no usa nombres ni correos: conserva solo contactos con ese mismo ID.
                val disponibles = contactos.filter { it.organizacionId == estado.organizacionId }
                Text("Contacto: ${estado.nombreContacto.ifBlank { "Sin información" }}")
                Selector("Elegir contacto",
                "Seleccionar",
                disponibles.map {
                    "${it.id}: ${it.nombre}"
                },
                enabled = !estado.guardando) { elegido ->
                    disponibles.firstOrNull {
                        "${it.id}: ${it.nombre}" == elegido
                    }
                    ?.let(viewModel::elegirContacto)
                }
            }
            if (estado.mensaje.isNotBlank()) Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
        }
    }
}
