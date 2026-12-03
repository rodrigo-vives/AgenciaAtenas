package com.agencia.atenas.ui.inicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import com.agencia.atenas.ui.componentes.*
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.utils.fechas.SituacionRecordatorio
import com.agencia.atenas.utils.fechas.situacionRecordatorio
import com.agencia.atenas.utils.validacion.Fechas

@Composable
fun InicioScreen(onLista: () -> Unit, onPerfil: () -> Unit, onOrganizaciones: () -> Unit,
    onContactos: () -> Unit, onSupervisor: () -> Unit, onSalir: () -> Unit,
    onSeguimiento: (Int, Int) -> Unit, onDetalle: (Int) -> Unit, viewModel: InicioViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var hoy by remember { mutableStateOf(Fechas.hoy()) }
    var todasTareas by rememberSaveable { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hoy = Fechas.hoy() }
    val tareas = estado.recordatorios.sortedBy { it.fechaProxima }
    val paraHoy = tareas.count { it.fechaProxima == hoy }
    val activos = estado.oportunidades.filter { it.estado !in listOf(EstadoOportunidad.DESCARTADO,
        EstadoOportunidad.ACTIVACION_REALIZADA, EstadoOportunidad.CERRADO) }
    val proximos = activos.filter { it.fechaInicio >= hoy }.sortedBy { it.fechaInicio }.take(3)
    val sinContacto = activos.filter { it.contactoId == null }
    val sinRespuesta = activos.filter { it.estado in listOf(EstadoOportunidad.PROPUESTA_ENVIADA, EstadoOportunidad.EN_ESPERA) }
    TemaMarca {
        Scaffold(topBar = { CabeceraMarca("Agencia Atenas", onPerfil = onPerfil, marca = true) }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text("Buen día, ${SesionActual.usuario.orEmpty()}", style = MaterialTheme.typography.headlineMedium)
                    Text("Tu actividad comercial de hoy", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                }
                if (estado.cargando) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                if (estado.mensaje.isNotBlank()) item { MensajeOperacion(estado.mensaje, estado.esError) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ResumenInicio(estado.oportunidades.size, "Oportunidades", R.drawable.ic_inicio_maletin, onLista, Modifier.weight(1f))
                        ResumenInicio(paraHoy, "Tareas para hoy", R.drawable.ic_inicio_calendario,
                            { todasTareas = true }, Modifier.weight(1f))
                    }
                }
                if (!estado.cargando) {
                    item {
                        Text("Prioridades", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        if (tareas.isEmpty()) EstadoVacioMarca("Todo al día", "No tienes acciones pendientes de resolver.")
                        else OutlinedCard(border = BorderStroke(1.dp, BordeTarjeta),
                            colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
                            val visibles = if (todasTareas) tareas else tareas.take(3)
                            visibles.forEachIndexed { i, tarea ->
                                val situacion = situacionRecordatorio(tarea.fechaProxima, hoy = hoy)
                                FilaInicio(tarea.proximaAccion, tarea.nombreOportunidad,
                                    R.drawable.ic_inicio_calendario,
                                    when(situacion) { SituacionRecordatorio.ATRASADO -> "Atrasada"; SituacionRecordatorio.HOY -> "Hoy"; else -> Fechas.visible(tarea.fechaProxima) },
                                    situacion == SituacionRecordatorio.ATRASADO) {
                                    onSeguimiento(tarea.oportunidadId, tarea.seguimientoId)
                                }
                                if (i < visibles.lastIndex) HorizontalDivider(color = BordeTarjeta)
                            }
                        }
                        if (tareas.size > 3) TextButton(onClick = { todasTareas = !todasTareas }, colors = BotonTexto.soloTexto()) {
                            Text(if (todasTareas) "Ver menos" else "Ver todas las tareas (${tareas.size})")
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("Próximos eventos", style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = onLista, colors = BotonTexto.soloTexto()) { Text("Ver todos") }
                        }
                        if (proximos.isEmpty()) EstadoVacioMarca("No hay eventos próximos", "Revisa tu cartera o registra una nueva oportunidad.")
                        else OutlinedCard(border = BorderStroke(1.dp, BordeTarjeta),
                            colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
                            proximos.forEachIndexed { i, evento ->
                                FilaInicio(evento.nombreOportunidad,
                                    listOf(Fechas.visible(evento.fechaInicio), evento.comuna).filter { it.isNotBlank() }.joinToString(" · "),
                                    R.drawable.ic_inicio_calendario) { onDetalle(evento.id) }
                                if (i < proximos.lastIndex) HorizontalDivider(color = BordeTarjeta)
                            }
                        }
                    }
                    item {
                        Text("Seguimiento comercial", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        AvisosInicio("Sin contacto", sinContacto.map { it.nombreOportunidad to { onDetalle(it.id) } })
                        AvisosInicio("Sin gestiones", estado.sinSeguimiento.map { it.nombreOportunidad to { onDetalle(it.id) } })
                        AvisosInicio("Propuestas sin respuesta", sinRespuesta.map { it.nombreOportunidad to { onDetalle(it.id) } })
                    }
                    if (SesionActual.esSupervisor) item {
                        OutlinedCard(onClick = onSupervisor, border = BorderStroke(1.dp, BordeTarjeta),
                            colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconoMarca(R.drawable.ic_inicio_panel)
                                Column(Modifier.weight(1f)) {
                                    Text("Panel de supervisor", style = MaterialTheme.typography.titleMedium)
                                    Text("Equipo y asignación de responsables", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                                }
                                IconoMarca(R.drawable.ic_marca_flecha)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenInicio(cantidad: Int, etiqueta: String, icono: Int, onClick: () -> Unit, modifier: Modifier) {
    OutlinedCard(onClick = onClick, modifier = modifier, border = BorderStroke(1.dp, BordeTarjeta),
        colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            IconoMarca(icono)
            Text(cantidad.toString(), style = MaterialTheme.typography.headlineMedium)
            Text(etiqueta, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FilaInicio(titulo: String, detalle: String, icono: Int, etiqueta: String? = null,
    atrasada: Boolean = false, onClick: () -> Unit) {
    Surface(onClick = onClick, color = FondoTarjeta, contentColor = TextoPrincipal) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconoMarca(icono)
                Column(Modifier.weight(1f)) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium)
                    Text(detalle, color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                }
                IconoMarca(R.drawable.ic_marca_flecha)
            }
            if (etiqueta != null) Box(Modifier.padding(start = 32.dp)) {
                EtiquetaMarca(etiqueta, if (atrasada) FondoError else FondoAvisoInicio,
                    if (atrasada) TextoError else TextoAvisoInicio)
            }
        }
    }
}

@Composable
private fun AvisosInicio(titulo: String, avisos: List<Pair<String, () -> Unit>>) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    OutlinedCard(Modifier.fillMaxWidth().padding(bottom = 8.dp), border = BorderStroke(1.dp, BordeTarjeta),
        colors = CardDefaults.outlinedCardColors(containerColor = FondoTarjeta)) {
        Surface(onClick = { abierto = !abierto }, color = FondoTarjeta) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                EtiquetaMarca(avisos.size.toString())
                Spacer(Modifier.width(8.dp)); Text(if (abierto) "−" else "+", color = ColorPrincipal)
            }
        }
        if (abierto) {
            if (avisos.isEmpty()) Text("No hay oportunidades en esta categoría", Modifier.padding(14.dp), color = TextoSecundario)
            avisos.forEach { (nombre, abrir) ->
                HorizontalDivider(color = BordeTarjeta)
                FilaInicio(nombre, "Ver oportunidad", R.drawable.ic_inicio_maletin, onClick = abrir)
            }
        }
    }
}
