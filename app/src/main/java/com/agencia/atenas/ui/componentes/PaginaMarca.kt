package com.agencia.atenas.ui.componentes

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.agencia.atenas.ui.theme.*
import com.agencia.atenas.utils.validacion.Fechas
import java.util.Calendar
import java.util.Locale

/** Estructura compartida: colores del tema, cabecera y acción fija fuera del scroll.
* Solo recibe callbacks: no consulta datos ni decide rutas de navegación.
*/
@Composable
fun PaginaMarca(titulo: String, onVolver: () -> Unit,
accion: (@Composable () -> Unit)? = null,
contenido: @Composable ColumnScope.() -> Unit) {
    TemaMarca {
        Scaffold(topBar = {
            Surface(color = FondoEncabezado, contentColor = TextoEncabezado) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    TextButton(onClick = onVolver, colors = BotonVolverEncabezado.soloTexto()) { Text("← Volver") }
                    Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                }
            }
        }, bottomBar = {
            if (accion != null) Surface(shadowElevation = 4.dp) {
                Box(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp)) { accion() }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido)
        }
    }
}

@Composable
fun TarjetaSeccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (titulo.isNotBlank()) Text(titulo, style = MaterialTheme.typography.titleLarge)
            contenido()
        }
    }
}

/** Permite escribir una fecha o elegirla; el ViewModel conserva la validación. */
@Composable
fun CampoFecha(etiqueta: String, valor: String, error: String? = null,
enabled: Boolean = true, onCambio: (String) -> Unit) {
    val context = LocalContext.current
    Campo(etiqueta, valor, error, enabled, onCambio)
    TextButton(colors = BotonTexto.soloTexto(), enabled = enabled, onClick = {
        val calendario = Calendar.getInstance()
        Fechas.aIso(valor)?.split("-")?.let { partes ->
            calendario.set(partes[0].toInt(), partes[1].toInt() - 1, partes[2].toInt())
        }
        DatePickerDialog(context, { _, anio, mes, dia ->
            onCambio(String.format(Locale.ROOT, "%02d/%02d/%04d", dia, mes + 1, anio))
        }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)).show()
    }) { Text("Elegir fecha en calendario") }
}
