package com.agencia.atenas.ui.catalogos

import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agencia.atenas.ui.componentes.*
import com.agencia.atenas.ui.ubicaciones.SelectoresUbicacion
import com.agencia.atenas.ui.theme.*

/** Dos catálogos reutilizan la presentación. La búsqueda solo filtra lo ya consultado.
* El formulario mantiene el mismo ViewModel al volver al listado, sin perder el borrador.
*/
@Composable
fun CatalogoScreen(esContacto: Boolean, onVolver: () -> Unit,
onHistorial: (Int) -> Unit = {}, viewModel: CatalogoViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val organizaciones by viewModel.organizaciones.collectAsStateWithLifecycle()
    val contactos by viewModel.contactos.collectAsStateWithLifecycle()
    var formulario by rememberSaveable(esContacto) { mutableStateOf(false) }
    var busqueda by rememberSaveable(esContacto) { mutableStateOf("") }
    // Solo cerrar después de la confirmación de Room; un error conserva el formulario.
    LaunchedEffect(estado.mensaje) {
        if (!estado.esError && estado.mensaje == "Registro guardado correctamente") formulario = false
    }
    BackHandler(enabled = formulario && !estado.guardando) { formulario = false }
    val titulo = if (formulario) {
        if (esContacto) "Nuevo contacto" else "Nueva organización"
    } else if (esContacto) "Contactos" else "Organizaciones"
    PaginaMarca(titulo, onVolver = { if (formulario) formulario = false else onVolver() },
    accion = if (formulario) ({
        Button(onClick = { viewModel.guardar(esContacto) }, colors = BotonGeneral.relleno(),
        enabled = !estado.guardando, modifier = Modifier.fillMaxWidth()) {
            Text(if (estado.guardando) "Guardando…" else if (esContacto) "Guardar contacto" else "Guardar organización")
        }
    }) else null) {
        if (formulario) {
            Text("Usa únicamente información ficticia. * Obligatorio.")
            TarjetaSeccion(if (esContacto) "Identificación" else "Datos generales") {
                Campo("Nombre *", estado.nombre, estado.errores["nombre"], !estado.guardando) { viewModel.cambiar("nombre", it) }
                if (esContacto) {
                    Selector("Organización *", organizaciones.firstOrNull { it.id == estado.organizacionId }?.nombre ?: "Seleccionar",
                    organizaciones.map { "${it.id}: ${it.nombre}" }, !estado.guardando) { viewModel.cambiar("organizacion", it.substringBefore(':')) }
                    estado.errores["organizacion"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Campo("Cargo", estado.cargo, estado.errores["cargo"], !estado.guardando) { viewModel.cambiar("cargo", it) }
                    Campo("Área", estado.area, estado.errores["area"], !estado.guardando) { viewModel.cambiar("area", it) }
                } else {
                    Campo("Tipo", estado.tipo, estado.errores["tipo"], !estado.guardando) { viewModel.cambiar("tipo", it) }
                    Campo("Rubro", estado.rubro, estado.errores["rubro"], !estado.guardando) { viewModel.cambiar("rubro", it) }
                }
            }
            if (esContacto) TarjetaSeccion("Datos de contacto") {
                Campo("Correo ficticio", estado.correo, estado.errores["correo"], !estado.guardando) { viewModel.cambiar("correo", it) }
                Campo("Teléfono ficticio", estado.telefono, estado.errores["telefono"], !estado.guardando) { viewModel.cambiar("telefono", it) }
                Campo("Medio preferente", estado.medio, estado.errores["medio"], !estado.guardando) { viewModel.cambiar("medio", it) }
            } else {
                TarjetaSeccion("Ubicación y presencia") {
                    val ubicaciones by viewModel.ubicaciones.estado.collectAsStateWithLifecycle()
                    SelectoresUbicacion(ubicaciones, estado.region, estado.comuna,
                        estado.errores["region"], estado.errores["comuna"], enabled = !estado.guardando,
                        onRegion = { viewModel.cambiar("region", it) },
                        onComuna = { viewModel.cambiar("comuna", it) },
                        onReintentar = viewModel.ubicaciones::reintentar)
                    Campo("Sitio web ficticio https://", estado.sitioWeb, estado.errores["sitioWeb"], !estado.guardando) { viewModel.cambiar("sitioWeb", it) }
                }
                TarjetaSeccion("Información adicional") {
                    Campo("Público asociado", estado.publicoAsociado, estado.errores["publicoAsociado"], !estado.guardando) { viewModel.cambiar("publicoAsociado", it) }
                    Campo("Observaciones", estado.observaciones, estado.errores["observaciones"], !estado.guardando) { viewModel.cambiar("observaciones", it) }
                }
            }
            TextButton(onClick = { formulario = false }, enabled = !estado.guardando, colors = BotonTexto.soloTexto()) { Text("Volver al listado") }
        } else {
            OutlinedTextField(value = busqueda, onValueChange = { busqueda = it }, singleLine = true,
            label = { Text(if (esContacto) "Buscar contacto" else "Buscar organización") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { formulario = true }, colors = BotonGeneral.relleno(), modifier = Modifier.fillMaxWidth()) {
                Text(if (esContacto) "+ Nuevo contacto" else "+ Nueva organización")
            }
            if (esContacto) {
                val visibles = contactos.filter { c ->
                    val org = organizaciones.firstOrNull { it.id == c.organizacionId }?.nombre.orEmpty()
                    "$org ${c.nombre} ${c.cargo} ${c.correo}".contains(busqueda.trim(), ignoreCase = true)
                }
                Text("${visibles.size} contactos", style = MaterialTheme.typography.titleMedium)
                if (visibles.isEmpty()) Text("No hay contactos que mostrar")
                visibles.forEach { c ->
                    TarjetaSeccion(c.nombre) {
                        Text(organizaciones.firstOrNull { it.id == c.organizacionId }?.nombre.orEmpty())
                        Text("Cargo: ${c.cargo} · Área: ${c.area}")
                        Text("Correo: ${c.correo}")
                        Text("Teléfono: ${c.telefono} · Medio: ${c.medio}")
                        OutlinedButton(onClick = { onHistorial(c.id) }, colors = BotonContorno.contorno(), modifier = Modifier.fillMaxWidth()) { Text("Ver historial") }
                    }
                }
            } else {
                val visibles = organizaciones.filter { "${it.nombre} ${it.tipo} ${it.rubro} ${it.comuna}".contains(busqueda.trim(), ignoreCase = true) }
                Text("${visibles.size} organizaciones", style = MaterialTheme.typography.titleMedium)
                if (visibles.isEmpty()) Text("No hay organizaciones que mostrar")
                visibles.forEach { o ->
                    TarjetaSeccion(o.nombre) {
                        Text("${o.tipo} · ${o.rubro}")
                        Text("${o.comuna} · ${o.region}")
                        Text("Sitio web: ${o.sitioWeb}")
                        Text("Público: ${o.publicoAsociado}")
                        Text("Observaciones: ${o.observaciones}")
                        OutlinedButton(onClick = { onHistorial(o.id) }, colors = BotonContorno.contorno(), modifier = Modifier.fillMaxWidth()) { Text("Ver eventos e historial") }
                    }
                }
            }
        }
        MensajeOperacion(estado.mensaje, estado.esError)
    }
}
