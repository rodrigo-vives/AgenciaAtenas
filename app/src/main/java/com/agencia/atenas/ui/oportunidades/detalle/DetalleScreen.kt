package com.agencia.atenas.ui.oportunidades.detalle

import androidx.compose.material3.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.Alignment
import com.agencia.atenas.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agencia.atenas.ui.theme.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.ui.componentes.MensajeOperacion
import com.agencia.atenas.ui.componentes.Selector
import com.agencia.atenas.ui.componentes.CabeceraMarca
import com.agencia.atenas.ui.componentes.EtiquetaMarca
import com.agencia.atenas.ui.componentes.FilaDatoMarca
import com.agencia.atenas.ui.componentes.IconoMarca
import com.agencia.atenas.ui.evidencias.RecursosOportunidad
import com.agencia.atenas.data.oportunidades.EstadoOportunidad
import com.agencia.atenas.data.oportunidades.estadosPermitidos
import com.agencia.atenas.utils.validacion.Fechas
import com.agencia.atenas.ui.theme.relleno
import com.agencia.atenas.ui.theme.BotonGeneral

/**
* Consulta una oportunidad ya guardada y muestra todos sus datos. Desde aquí se abre
* Editar o Seguimiento. El cambio de estado se solicita al ViewModel y se autoriza en Repository.
*/

@Composable
fun DetalleScreen(id: Int,
onVolver: () -> Unit,
onEditar: () -> Unit,
onSeguimiento: () -> Unit,
onResultado: () -> Unit,
viewModel: DetalleViewModel = viewModel()) {
    // La consulta entrega un StateFlow. collectAsStateWithLifecycle lo convierte en estado observable
    // para Compose y recoge sus valores mientras el ciclo de vida está activo. Así un cambio en Room
    // puede actualizar la pantalla sin consultar manualmente después de cada guardado.
    val estadoFormulario by viewModel.uiState.collectAsStateWithLifecycle()

    // CAMBIO: recargar al regresar de Editar para no mostrar el detalle antiguo.
    // ON_RESUME ocurre cuando la pantalla vuelve al primer plano. Se recarga el detalle al regresar
    // de Editar para mostrar los valores nuevos, aunque se haya conservado la instancia del ViewModel.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargar(id)
    }
    // La pestaña es estado visual; los datos y permisos permanecen en ViewModel/Repository.
    var seccion by rememberSaveable(id) { mutableStateOf(0) }
    TemaMarca {
        Scaffold(
        topBar = {
            CabeceraMarca("Detalle de oportunidad", onVolver)
        },
        bottomBar = {
            // Estas acciones quedan fuera del desplazamiento para encontrarlas siempre.
            Surface(shadowElevation = 4.dp) {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEditar, colors = BotonContorno.contorno(), border = BorderStroke(1.dp, BotonContorno.borde),
                        enabled = estadoFormulario.item != null && !estadoFormulario.ocupado, modifier = Modifier.weight(1f).heightIn(min = Medidas.boton)) {
                        IconoMarca(R.drawable.ic_marca_editar); Spacer(Modifier.width(6.dp)); Text("Editar")
                    }
                    Button(onClick = onSeguimiento, colors = BotonGeneral.relleno(), enabled = estadoFormulario.item != null && !estadoFormulario.ocupado,
                        modifier = Modifier.weight(1f).heightIn(min = Medidas.boton)) { Text("Nueva gestión") }
                }
            }
        }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (estadoFormulario.cargando) CircularProgressIndicator()
                estadoFormulario.item?.let { item ->
                    OutlinedCard(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, BordeTarjeta),
                        colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.nombreOportunidad, style = MaterialTheme.typography.headlineSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                EtiquetaMarca(item.estado.etiqueta,
                                    if (item.estado == EstadoOportunidad.CONFIRMADO) FondoOportunidadConfirmada else FondoDestacadoSuave,
                                    if (item.estado == EstadoOportunidad.CONFIRMADO) TextoOportunidadConfirmada else TextoDestacadoSuave)
                                EtiquetaMarca("Prioridad ${item.prioridad.lowercase()}", FondoAvisoInicio, TextoAvisoInicio)
                            }
                            FilaDatoMarca(R.drawable.ic_inicio_calendario, Fechas.visible(item.fechaInicio))
                            if (item.horario.isNotBlank()) Text(item.horario, color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                            FilaDatoMarca(R.drawable.ic_marca_ubicacion, listOf(item.comuna, item.region).filter { it.isNotBlank() }.joinToString(", "))
                            FilaDatoMarca(R.drawable.ic_inicio_contactos, "${item.responsable} · Responsable")
                            Selector("Cambiar estado", item.estado.etiqueta, estadosPermitidos(item.estado).map { it.etiqueta }, !estadoFormulario.ocupado) { elegido ->
                                viewModel.cambiarEstado(EstadoOportunidad.entries.first { it.etiqueta == elegido })
                            }
                        }
                    }
                    PrimaryTabRow(selectedTabIndex = seccion, containerColor = FondoPantalla) {
                        listOf("Información", "Historial", "Fotos").forEachIndexed { indice, titulo ->
                            Tab(selected = seccion == indice, onClick = { seccion = indice }, text = { Text(titulo) })
                        }
                    }
                    if (seccion == 1) {
                        Text("Gestiones y resultados", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = onSeguimiento, colors = BotonTexto.soloTexto()) { Text("Abrir seguimiento y resolver pendientes") }
                        if (estadoFormulario.historial.isEmpty()) Text("Todavía no hay gestiones registradas")
                        estadoFormulario.historial.forEach { registro ->
                            OutlinedCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(registro.accion, style = MaterialTheme.typography.titleMedium)
                                    Dato("Fecha", registro.fechaHora)
                                    Dato("Autor", registro.responsable)
                                    Dato("Resultado", registro.resultado)
                                    Dato("Próxima acción", registro.proximaAccion)
                                    Dato("Fecha próxima", Fechas.visible(registro.fechaProxima))
                                    Dato("Observaciones", registro.observaciones)
                                    if (registro.seguimiento.resueltaPorId != null) Dato("Resolución", registro.resultadoResolucion.orEmpty())
                                }
                            }
                        }
                        if (estadoFormulario.resultados.isNotEmpty()) {
                            Text("Resultados de activación", style = MaterialTheme.typography.titleLarge)
                            estadoFormulario.resultados.forEach { resultado ->
                                OutlinedCard {
                                    Dato("Realización", Fechas.visible(resultado.indicadores.fechaRealizacion))
                                    Dato("Autor", resultado.responsable)
                                    Dato("Evaluación", resultado.evaluacion)
                                    Dato("Asistentes", resultado.indicadores.asistentes?.toString().orEmpty())
                                    Dato("Contactos generados", resultado.indicadores.contactosGenerados?.toString().orEmpty())
                                    Dato("Interesados", resultado.indicadores.interesados?.toString().orEmpty())
                                    Dato("Inscripciones", resultado.indicadores.inscripciones?.toString().orEmpty())
                                    Dato("Observaciones", resultado.observaciones)
                                    Dato("Aprendizajes", resultado.indicadores.aprendizajes)
                                }
                            }
                        }
                    }
                    if (seccion == 2) RecursosOportunidad(item, mostrarCalendario = false)
                    if (seccion == 0) {
                        RecursosOportunidad(item, mostrarFotos = false)
                        if (item.estado in listOf(EstadoOportunidad.CONFIRMADO, EstadoOportunidad.ACTIVACION_REALIZADA, EstadoOportunidad.CERRADO)) {
                            OutlinedButton(onClick = onResultado, colors = BotonContorno.contorno()) { Text("Registrar resultado") }
                        }
                        BloqueInformacion("Organización y contacto") {
                            Dato("Organización",
                            item.nombreOrganizacion)
                            Dato("Tipo de organización",
                            item.tipoOrganizacion)
                            Dato("Rubro",
                            item.rubroOrganizacion)
                            Dato("Nombre del contacto",
                            item.nombreContacto)
                            Dato("Cargo",
                            item.cargoContacto)
                            Dato("Área",
                            item.areaContacto)
                            Dato("Correo ficticio",
                            item.correoContacto)
                            Dato("Teléfono ficticio",
                            item.telefonoContacto)
                            Dato("Medio preferente",
                            item.medioContactoPreferente)
                        }
                        BloqueInformacion("Información comercial") {

                            // CAMBIO: se muestran todos los datos, incluidos los que antes solo estaban en Crear.
                            Dato("Tipo de oportunidad",
                            item.tipoOportunidad)
                            Dato("Descripción",
                            item.descripcion)
                            Dato("Fuente de información",
                            item.fuenteInformacion)
                            Dato("Fecha de detección (DD/MM/AAAA)",
                            Fechas.visible(item.fechaDeteccion))
                            Dato("Responsable",
                            item.responsable)
                            Dato("Prioridad (Alta, Media o Baja)",
                            item.prioridad)
                            Dato("Potencial comercial",
                            item.potencialComercial)
                        }
                        BloqueInformacion("Datos del evento") {
                            Dato("Fecha de inicio (DD/MM/AAAA)",
                            Fechas.visible(item.fechaInicio))
                            Dato("Fecha de término (DD/MM/AAAA)",
                            Fechas.visible(item.fechaTermino))
                            Dato("Horario (HH:mm a HH:mm)",
                            item.horario)
                            Dato("Ubicación general",
                            item.ubicacionGeneral)
                            Dato("Comuna",
                            item.comuna)
                            Dato("Región",
                            item.region)
                            Dato("Público esperado",
                            item.publicoEsperado)
                            Dato("Público objetivo",
                            item.publicoObjetivo)
                            Dato("Cantidad estimada de asistentes",
                            item.cantidadAsistentes?.toString().orEmpty())
                            Dato("Condiciones de participación",
                            item.condicionesParticipacion)
                            Dato("Requisitos",
                            item.requisitos)
                            Dato("Espacios disponibles",
                            item.espaciosDisponibles)
                            Dato("Costo referencial ficticio (número CLP)",
                            item.costosReferenciales)
                        }

                        BloqueInformacion("Registro y observaciones") {
                            Dato("Última actualización",
                            item.fechaUltimaActualizacion)
                            Dato("Observaciones anteriores",
                            item.historialObservaciones)
                        }
                    }
                }
                MensajeOperacion(estadoFormulario.mensaje, estadoFormulario.esError)
            }
        }

    }
}

/** Cada grupo conserva todos sus campos dentro de una tarjeta legible. */
@Composable
private fun BloqueInformacion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, BordeTarjeta),
        colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            contenido()
        }
    }
}

@Composable
fun Dato(etiqueta: String,
valor: String) {
    if (valor.isBlank()) return
    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(etiqueta, color = TextoSecundario, style = MaterialTheme.typography.labelMedium)
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}
