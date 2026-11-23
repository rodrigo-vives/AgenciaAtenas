package com.agencia.atenas.ui.inicio

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.ui.componentes.MensajeOperacion
import com.agencia.atenas.ui.componentes.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.runtime.saveable.rememberSaveable
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.ui.componentes.Selector
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.ui.theme.soloTexto
import com.agencia.atenas.ui.theme.BotonTexto

/**
* Lista global y selección del ejecutivo responsable. No permite entrar con rol ejecutivo.
* La asignación pasa al ViewModel y Repository vuelve a comprobar el permiso.
*/

@Composable
fun SupervisorScreen(onVolver: () -> Unit,
onDetalle: (Int) -> Unit,
viewModel: InicioViewModel = viewModel()) {
    // La consulta entrega un StateFlow. collectAsStateWithLifecycle lo convierte en estado observable
    // para Compose y recoge sus valores mientras el ciclo de vida está activo. Así un cambio en Room
    // puede actualizar la pantalla sin consultar manualmente después de cada guardado.
    val estadoFormulario by viewModel.uiState.collectAsStateWithLifecycle()
    val ejecutivos by viewModel.ejecutivos.collectAsStateWithLifecycle()
    var busqueda by rememberSaveable { mutableStateOf("") }
    PaginaMarca("Panel de supervisor", onVolver) {
        if (!SesionActual.esSupervisor) Text("Acceso no autorizado")
        else {
            Text("Asigna responsables y revisa las oportunidades")
            OutlinedTextField(value = busqueda, onValueChange = { busqueda = it }, singleLine = true,
            label = { Text("Buscar oportunidad") }, modifier = Modifier.fillMaxWidth())
            if (estadoFormulario.cargando) CircularProgressIndicator()
            val visibles = estadoFormulario.oportunidades.filter { it.nombreOportunidad.contains(busqueda.trim(), true) }
            if (visibles.isEmpty() && !estadoFormulario.cargando) Text("No hay oportunidades que mostrar")
            visibles.forEach { item ->
                // La selección es un borrador local por oportunidad, no una escritura automática.
                key(item.id) {
                    var seleccionado by rememberSaveable(item.id, item.responsableId) { mutableStateOf(0) }
                    TarjetaSeccion(item.nombreOportunidad) {
                        Text(item.nombreOrganizacion)
                        Text(item.estado.etiqueta, color = MaterialTheme.colorScheme.primary)
                        Text("Responsable actual: ${item.responsable}")
                        Selector("Asignar a", ejecutivos.firstOrNull { it.id == seleccionado }?.usuario ?: "Seleccionar ejecutivo",
                        ejecutivos.map { "${it.id}: ${it.usuario}" }, !estadoFormulario.ocupado) {
                            seleccionado = it.substringBefore(':').toIntOrNull() ?: 0
                        }
                        Button(colors = BotonGeneral.relleno(), enabled = !estadoFormulario.ocupado && seleccionado > 0 && seleccionado != item.responsableId,
                        modifier = Modifier.fillMaxWidth(), onClick = { viewModel.asignar(item.id, seleccionado) }) { Text("Asignar responsable") }
                        TextButton(colors = BotonTexto.soloTexto(), onClick = { onDetalle(item.id) }) { Text("Ver detalle") }
                    }
                }
            }
            MensajeOperacion(estadoFormulario.mensaje, estadoFormulario.esError)
        }
    }
}
