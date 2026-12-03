package com.agencia.atenas.ui.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.agencia.atenas.R
import androidx.compose.ui.unit.dp
import com.agencia.atenas.ui.theme.contorno
import com.agencia.atenas.ui.theme.soloTexto
import com.agencia.atenas.ui.theme.BotonContorno
import com.agencia.atenas.ui.theme.BotonTexto

/*
 * Estos Composables reciben datos y funciones por parámetros, por eso sirven en varias pantallas.
 * Campo no valida: solo dibuja el error recibido. Pagina no sabe a qué ruta volver: llama onVolver.
 * Selector mantiene abierto/cerrado el menú localmente porque es un detalle visual; el valor
 * seleccionado lo conserva el ViewModel. Así se distingue estado visual de datos del formulario.
 */


/**
 * Componentes compartidos que antes estaban dentro de CrearScreen.
 * Aquí solo hay presentación. Las reglas de negocio permanecen en el ViewModel/Repository.
 */

// Estructura común para pantallas con un formulario o contenido desplazable.
@Composable
fun Pagina(
    titulo: String,
    onVolver: () -> Unit,
    mostrarVolver: Boolean = true,
    contenido: @Composable ColumnScope.() -> Unit
) {
    PaginaMarca(titulo, onVolver, mostrarVolver = mostrarVolver, contenido = contenido)
}

// Un campo siempre muestra el valor recibido y comunica la edición mediante onCambio.
// error = null significa que no hay mensaje de validación que mostrar.
@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    error: String? = null,
    enabled: Boolean = true,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        enabled = enabled,
        label = { Text(etiqueta) },
        isError = error != null,
        colors = coloresCampoMarca(),
        shape = MaterialTheme.shapes.medium,
        // El ícono y el mensaje acompañan al color: el error no depende de distinguir rojo.
        trailingIcon = if (error != null) {
            { Icon(painterResource(R.drawable.ic_error_formulario), contentDescription = "Campo con error") }
        } else null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        modifier = Modifier.fillMaxWidth()
    )
}

// El menú solo necesita recordar si está abierto. La selección la conserva el ViewModel.
@Composable
fun Selector(
    etiqueta: String,
    valor: String,
    opciones: List<String>,
    enabled: Boolean = true,
    onElegir: (String) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(value = valor, onValueChange = {}, readOnly = true,
            label = { Text(etiqueta) }, singleLine = true, enabled = enabled,
            colors = coloresCampoMarca(), shape = MaterialTheme.shapes.medium,
            trailingIcon = { Text("⌄", style = MaterialTheme.typography.titleLarge) },
            modifier = Modifier.fillMaxWidth())
        // La superficie recibe el toque sin abrir teclado ni modificar la selección por su cuenta.
        Surface(onClick = { abierto = true }, enabled = enabled && opciones.isNotEmpty(),
            color = androidx.compose.ui.graphics.Color.Transparent,
            modifier = Modifier.matchParentSize().semantics { contentDescription = "$etiqueta: $valor" },
            shape = MaterialTheme.shapes.medium) {}
        DropdownMenu(
            expanded = abierto,
            onDismissRequest = { abierto = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        abierto = false
                        onElegir(opcion)
                    }
                )
            }
        }
    }
}
