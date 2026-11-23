package com.agencia.atenas.ui.oportunidades.detalle

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.utils.validacion.Fechas
import com.agencia.atenas.ui.componentes.Campo
import com.agencia.atenas.ui.componentes.MensajeOperacion
import com.agencia.atenas.ui.componentes.Pagina
import com.agencia.atenas.ui.theme.*
import java.util.Calendar
import java.util.Locale

/** Registrar lo realizado y programar otra tarea son decisiones separadas.
* El ViewModel conserva el borrador al cambiar de pestaña y valida antes de guardar.
*/
@Composable
fun SeguimientoScreen(
id: Int,
onVolver: () -> Unit,
pendienteInicialId: Int = 0,
viewModel: DetalleViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var seccion by rememberSaveable(id) { mutableStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar(id, pendienteInicialId) }

    TemaMarca {
        Pagina("Nueva gestión", onVolver) {
            if (estado.cargando) CircularProgressIndicator()
            estado.item?.let { oportunidad ->
                Text(oportunidad.nombreOportunidad, style = MaterialTheme.typography.titleLarge)
                val resolviendo = estado.pendienteEnResolucionId != null
                TabRow(selectedTabIndex = seccion) {
                    listOf("Registrar", "Historial").forEachIndexed { indice, titulo ->
                        Tab(selected = seccion == indice, onClick = { seccion = indice }, text = { Text(titulo) })
                    }
                }
                if (seccion == 0) {
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(if (resolviendo) "Completar tarea: ${estado.accion}" else "¿Qué hiciste?",
                            style = MaterialTheme.typography.titleLarge)
                            if (resolviendo) {
                                Text("Fecha programada: ${estado.fechaAccionProgramada}")
                                Text("Escribe el resultado para completar esta tarea.")
                            }
                            Campo("Acción realizada *", estado.accion, estado.errores["accion"],
                            !estado.ocupado && !resolviendo) { viewModel.cambiar("accion", it) }
                            Campo("Resultado *", estado.resultado, estado.errores["resultado"],
                            !estado.ocupado) { viewModel.cambiar("resultado", it) }
                            Campo("Observaciones (opcional)", estado.observaciones, estado.errores["observaciones"],
                            !estado.ocupado) { viewModel.cambiar("observaciones", it) }
                        }
                    }
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Text("Programar próxima acción", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                Switch(checked = estado.programarProxima, onCheckedChange = viewModel::programarProxima,
                                enabled = !estado.ocupado)
                            }
                            if (estado.programarProxima) {
                                Campo("Próxima acción *", estado.proximaAccion, estado.errores["proximaAccion"],
                                !estado.ocupado) { viewModel.cambiar("proximaAccion", it) }
                                Campo("Fecha * (DD/MM/AAAA)", estado.fechaProxima, estado.errores["fechaProxima"],
                                !estado.ocupado) { viewModel.cambiar("fechaProxima", it) }
                                OutlinedButton(colors = BotonContorno.contorno(), enabled = !estado.ocupado, onClick = {
                                    // El calendario usa meses desde cero; el texto del formulario usa DD/MM/AAAA.
                                    val calendario = Calendar.getInstance()
                                    Fechas.aIso(estado.fechaProxima)?.let { iso ->
                                        val partes = iso.split("-")
                                        calendario.set(partes[0].toInt(), partes[1].toInt() - 1, partes[2].toInt())
                                    }
                                    DatePickerDialog(context, { _, anio, mes, dia ->
                                        viewModel.cambiar("fechaProxima", String.format(Locale.ROOT, "%02d/%02d/%04d", dia, mes + 1, anio))
                                    }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)).show()
                                }) { Text("Elegir fecha en calendario") }
                                Text("La acción y la fecha son obligatorias solo al programar.")
                            } else {
                                Text("Opcional. Puedes guardar sin agendar otra tarea.")
                            }
                        }
                    }
                    Button(colors = BotonGeneral.relleno(), modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.registrar() }, enabled = !estado.ocupado) {
                        Text(if (estado.ocupado) "Guardando…" else if (resolviendo) "Completar tarea y guardar" else "Guardar gestión")
                    }
                    TextButton(colors = BotonTexto.soloTexto(), onClick = { viewModel.limpiarFormulario() }, enabled = !estado.ocupado) {
                        Text(if (resolviendo) "Cancelar resolución y limpiar" else "Limpiar formulario")
                    }
                } else {
                    if (estado.historial.isEmpty()) Text("No hay gestiones registradas")
                    estado.historial.forEach { gestion ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${gestion.fechaHora} · ${gestion.responsable}")
                                Dato("Acción", gestion.accion)
                                Dato("Resultado", gestion.resultado)
                                Dato("Observaciones", gestion.observaciones)
                                if (gestion.proximaAccion.isNotBlank()) {
                                    Dato("Acción programada", gestion.proximaAccion)
                                    Dato("Fecha programada", Fechas.visible(gestion.fechaProxima))
                                    if (gestion.seguimiento.resueltaPorId != null) {
                                        Dato("Completada el", gestion.fechaResolucion.orEmpty())
                                        Dato("Completada por", gestion.autorResolucion.orEmpty())
                                        Dato("Resultado registrado", gestion.resultadoResolucion.orEmpty())
                                    } else {
                                        Text("Acción todavía sin completar")
                                        if (!resolviendo) {
                                            TextButton(colors = BotonTexto.soloTexto(), onClick = {
                                                viewModel.prepararResolucion(gestion.seguimiento.id)
                                                // Solo cambia al formulario si se pudo seleccionar la tarea.
                                                if (viewModel.uiState.value.pendienteEnResolucionId == gestion.seguimiento.id) seccion = 0
                                            },
                                            enabled = !estado.ocupado) {
                                                Text("Registrar resultado de esta acción")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Visible en ambas pestañas, incluso si no se pudo elegir una tarea por tener un borrador.
                MensajeOperacion(estado.mensaje, estado.esError)
            }
            if (estado.item == null && estado.mensaje.isNotBlank()) Text(estado.mensaje)
        }
    }
}
