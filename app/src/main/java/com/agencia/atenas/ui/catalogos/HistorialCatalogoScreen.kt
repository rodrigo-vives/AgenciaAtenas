package com.agencia.atenas.ui.catalogos

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.utils.validacion.Fechas
import com.agencia.atenas.ui.componentes.MensajeOperacion
import com.agencia.atenas.ui.componentes.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.ui.oportunidades.detalle.Dato
import com.agencia.atenas.ui.theme.soloTexto
import com.agencia.atenas.ui.theme.BotonTexto

/**
* Reutiliza la misma presentación para contacto u organización. El booleano decide
* qué consulta solicita al ViewModel; esta pantalla no filtra permisos ni consulta SQL.
*/
@Composable
fun HistorialCatalogoScreen(id: Int, esContacto: Boolean, onVolver: () -> Unit,
onDetalle: (Int) -> Unit, viewModel: HistorialCatalogoViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(id, esContacto) { viewModel.cargar(id, esContacto) }
    var seccion by rememberSaveable(id, esContacto) { mutableStateOf(0) }
    PaginaMarca(if (esContacto) "Historial del contacto" else "Eventos e historial", onVolver) {
        if (estado.cargando) CircularProgressIndicator()
        Text(estado.nombre, style = MaterialTheme.typography.titleLarge)
        Text("Solo se muestra la información de oportunidades que puedes consultar.")
        if (estado.mensaje.isNotBlank()) MensajeOperacion(estado.mensaje, true)
        PrimaryTabRow(selectedTabIndex = seccion, containerColor = FondoPantalla) {
            listOf("Oportunidades", "Gestiones").forEachIndexed { indice, titulo ->
                Tab(selected = seccion == indice, onClick = { seccion = indice }, text = { Text(titulo) })
            }
        }
        if (seccion == 0) {
            if (!estado.cargando && estado.eventos.isEmpty()) Text("No hay oportunidades relacionadas visibles")
            estado.eventos.forEach { evento ->
                TarjetaSeccion(evento.nombreOportunidad) {
                    Text("${Fechas.visible(evento.fechaInicio)} · ${evento.comuna}")
                    Text(evento.estado.etiqueta, color = MaterialTheme.colorScheme.primary)
                    TextButton(colors = BotonTexto.soloTexto(), onClick = { onDetalle(evento.id) }) { Text("Ver oportunidad") }
                }
            }
        } else {
            Text("Gestiones realizadas", style = MaterialTheme.typography.titleMedium)
            if (!estado.cargando && estado.historial.isEmpty()) Text("No hay gestiones registradas visibles")
            estado.historial.forEach { item ->
                TarjetaSeccion(item.seguimiento.accion) {
                    Dato("Oportunidad", item.nombreOportunidad)
                    Dato("Fecha y autor", "${item.seguimiento.fechaHora} · ${item.responsable}")
                    Dato("Acción", item.seguimiento.accion)
                    Dato("Resultado", item.seguimiento.resultado)
                    Dato("Observaciones", item.seguimiento.observaciones)
                    TextButton(colors = BotonTexto.soloTexto(), onClick = { onDetalle(item.seguimiento.oportunidadId) }) { Text("Ver oportunidad") }
                }
            }
        }
    }
}
