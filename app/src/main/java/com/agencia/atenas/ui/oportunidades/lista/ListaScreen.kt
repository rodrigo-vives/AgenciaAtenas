package com.agencia.atenas.ui.oportunidades.lista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.R
import com.agencia.atenas.data.oportunidades.EstadoOportunidad
import com.agencia.atenas.data.oportunidades.OportunidadDetalle
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.ui.componentes.*
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.utils.fechas.diasDeAlertaEvento
import com.agencia.atenas.utils.validacion.Fechas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(onIrACrear: () -> Unit, onIrADetalle: (Int) -> Unit,
    onCerrarSesion: () -> Unit, onEditar: (Int) -> Unit, onSeguimiento: (Int) -> Unit,
    onVolver: () -> Unit, viewModel: ListaViewModel = viewModel(), onPerfil: (() -> Unit)? = null) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var filtrosAbiertos by rememberSaveable { mutableStateOf(false) }
    var categoria by rememberSaveable { mutableStateOf(0) }
    var hoy by remember { mutableStateOf(Fechas.hoy()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hoy = Fechas.hoy() }
    val tipos = estado.gestiones.map { it.tipoOportunidad }.filter { it.isNotBlank() }.distinct().sorted()
    val organizaciones = estado.gestiones.filter { it.organizacionId != null }.distinctBy { it.organizacionId }
        .associate { "${it.organizacionId}: ${it.nombreOrganizacion}" to it.organizacionId }
    val responsables = estado.gestiones.distinctBy { it.responsableId }
        .associate { "${it.responsableId}: ${it.responsable}" to it.responsableId }
    val finales = listOf(EstadoOportunidad.CERRADO, EstadoOportunidad.DESCARTADO, EstadoOportunidad.ACTIVACION_REALIZADA)
    val visibles = estado.gestionesFiltradas.filter { when (categoria) {
        1 -> it.estado !in finales
        2 -> it.estado in listOf(EstadoOportunidad.EN_ESPERA, EstadoOportunidad.REQUIERE_SEGUIMIENTO,
            EstadoOportunidad.CONTACTO_PENDIENTE, EstadoOportunidad.PROPUESTA_ENVIADA)
        else -> true
    } }
    TemaMarca {
        Scaffold(topBar = { CabeceraMarca("Oportunidades", onPerfil = onPerfil) },
            floatingActionButton = {
                ExtendedFloatingActionButton(onClick = onIrACrear, containerColor = BotonGeneral.fondo,
                    contentColor = BotonGeneral.texto, shape = MaterialTheme.shapes.large,
                    icon = { IconoMarca(R.drawable.ic_marca_mas) }, text = { Text("Nueva oportunidad") })
            }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CampoBusqueda(estado.textoBusqueda, "Buscar oportunidad", viewModel::cambiarBusqueda, Modifier.weight(1f))
                        FilledTonalIconButton(onClick = { filtrosAbiertos = true }, modifier = Modifier.size(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = FondoTarjeta, contentColor = TextoPrincipal)) {
                            BadgedBox(badge = { if (estado.cantidadFiltros > 0) Badge { Text(estado.cantidadFiltros.toString()) } }) {
                                IconoMarca(R.drawable.ic_marca_filtro, "Filtros")
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Todas", "Activas", "Pendientes").forEachIndexed { indice, titulo ->
                            FilterChip(selected = categoria == indice, onClick = { categoria = indice }, label = { Text(titulo) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ColorPrincipal,
                                    selectedLabelColor = TextoBotonPrincipal, containerColor = FondoTarjeta, labelColor = TextoSecundario))
                        }
                    }
                    if (estado.cantidadFiltros > 0) TextButton(onClick = { viewModel.limpiarFiltros(); categoria = 0 },
                        colors = BotonTexto.soloTexto()) { Text("Limpiar filtros (${estado.cantidadFiltros})") }
                    Text("${visibles.size} de ${estado.gestiones.size} oportunidades", color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall)
                }
                if (estado.cargando) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                if (estado.mensajeError.isNotBlank()) item { MensajeOperacion(estado.mensajeError, true) }
                if (estado.erroresFechas.isNotEmpty()) item {
                    MensajeOperacion("Corrige el rango de fechas en Filtros", true)
                }
                if (!estado.cargando && visibles.isEmpty()) item {
                    EstadoVacioMarca("No hay oportunidades para mostrar",
                        if (estado.gestiones.isEmpty()) "Crea la primera oportunidad para comenzar." else "Prueba otra búsqueda o limpia los filtros.")
                }
                items(visibles, key = { it.id }) { gestion ->
                    TarjetaGestion(gestion, hoy, { onIrADetalle(gestion.id) }, { onEditar(gestion.id) }, { onSeguimiento(gestion.id) })
                }
            }
        }
        if (filtrosAbiertos) ModalBottomSheet(onDismissRequest = { filtrosAbiertos = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = FondoPantalla) {
            Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Filtrar oportunidades", style = MaterialTheme.typography.titleLarge)
                        Selector("Estado", EstadoOportunidad.entries.firstOrNull { it.name == estado.filtroEstado }?.etiqueta ?: "Todos",
                            listOf("Todos") + EstadoOportunidad.entries.map { it.etiqueta }) { elegido ->
                            viewModel.cambiarFiltroEstado(EstadoOportunidad.entries.firstOrNull { it.etiqueta == elegido }?.name.orEmpty())
                        }
                        Selector("Prioridad", estado.filtroPrioridad.ifBlank { "Todas" }, listOf("Todas", "Alta", "Media", "Baja")) {
                            viewModel.cambiarPrioridad(if (it == "Todas") "" else it)
                        }
                        Selector("Tipo", estado.filtroTipo.ifBlank { "Todos" }, listOf("Todos") + tipos) {
                            viewModel.cambiarTipo(if (it == "Todos") "" else it)
                        }
                        Campo("Comuna, región o ubicación", estado.filtroUbicacion, onCambio = viewModel::cambiarUbicacion)
                        Selector("Organización", organizaciones.entries.firstOrNull { it.value == estado.filtroOrganizacionId }?.key ?: "Todas",
                            listOf("Todas") + organizaciones.keys) { viewModel.cambiarOrganizacion(organizaciones[it]) }
                        if (SesionActual.esSupervisor) {
                            Selector("Responsable", responsables.entries.firstOrNull { it.value == estado.filtroResponsableId }?.key ?: "Todos",
                                listOf("Todos") + responsables.keys) { viewModel.cambiarResponsable(responsables[it]) }
                        }
                        Text("Rango de fecha de inicio del evento (incluye ambos días)")
                        Campo("Desde DD/MM/AAAA", estado.fechaDesde, estado.erroresFechas["desde"], onCambio = viewModel::cambiarDesde)
                        Campo("Hasta DD/MM/AAAA", estado.fechaHasta, estado.erroresFechas["hasta"], onCambio = viewModel::cambiarHasta)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { viewModel.limpiarFiltros(); categoria = 0 }, colors = BotonContorno.contorno(),
                        modifier = Modifier.weight(1f)) { Text("Limpiar") }
                    Button(onClick = { filtrosAbiertos = false }, enabled = estado.erroresFechas.isEmpty(),
                        colors = BotonGeneral.relleno(), modifier = Modifier.weight(1f)) { Text("Ver resultados") }
                }
            }
        }
    }
}

@Composable
fun TarjetaGestion(gestion: OportunidadDetalle, hoy: String = Fechas.hoy(), onClick: () -> Unit,
    onEditar: (() -> Unit)? = null, onSeguimiento: (() -> Unit)? = null) {
    val dias = diasDeAlertaEvento(gestion.fechaInicio, gestion.estado, hoy)
    val fondo = when (gestion.estado) {
        EstadoOportunidad.CONFIRMADO -> FondoOportunidadConfirmada
        EstadoOportunidad.EN_ESPERA, EstadoOportunidad.PROPUESTA_ENVIADA -> FondoOportunidadEnEspera
        EstadoOportunidad.DESCARTADO -> FondoOportunidadDescartada
        else -> FondoOportunidadNormal
    }
    val texto = when (gestion.estado) {
        EstadoOportunidad.CONFIRMADO -> TextoOportunidadConfirmada
        EstadoOportunidad.EN_ESPERA, EstadoOportunidad.PROPUESTA_ENVIADA -> TextoOportunidadEnEspera
        EstadoOportunidad.DESCARTADO -> TextoError
        else -> TextoSecundario
    }
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, BordeTarjeta),
        colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta, contentColor = TextoPrincipal)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(gestion.nombreOportunidad, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                IconoMarca(R.drawable.ic_marca_flecha, "Ver detalle")
            }
            if (gestion.nombreOrganizacion.isNotBlank()) FilaDatoMarca(R.drawable.ic_inicio_edificio, gestion.nombreOrganizacion)
            FilaDatoMarca(R.drawable.ic_inicio_calendario, listOf(Fechas.visible(gestion.fechaInicio), gestion.comuna)
                .filter { it.isNotBlank() }.joinToString(" · "))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                EtiquetaMarca(gestion.estado.etiqueta, fondo, texto)
                Text("Prioridad ${gestion.prioridad.lowercase()}", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
            }
            if (dias != null) EtiquetaMarca(when(dias) { 0 -> "Evento hoy"; 1 -> "Evento mañana"; else -> "Evento en $dias días" },
                if (dias == 0) FondoEventoHoy else FondoEventoProximo, if (dias == 0) TextoError else TextoAdvertencia)
            if (onEditar != null && onSeguimiento != null) {
                HorizontalDivider(color = BordeTarjeta)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onEditar, colors = BotonTextoSecundario.soloTexto(), modifier = Modifier.weight(1f)) {
                        IconoMarca(R.drawable.ic_marca_editar); Spacer(Modifier.width(6.dp)); Text("Editar")
                    }
                    TextButton(onClick = onSeguimiento, colors = BotonTexto.soloTexto(), modifier = Modifier.weight(1f)) {
                        IconoMarca(R.drawable.ic_inicio_calendario); Spacer(Modifier.width(6.dp)); Text("Gestionar")
                    }
                }
            }
        }
    }
}
