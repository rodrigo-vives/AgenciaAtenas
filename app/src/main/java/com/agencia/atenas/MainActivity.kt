package com.agencia.atenas

import android.os.Bundle
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import com.agencia.atenas.ui.componentes.AvisoConexion
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.agencia.atenas.ui.navegacion.Navegacion
import com.agencia.atenas.ui.theme.AgenciaAtenasTheme

/**
 * Punto de entrada que Android abre según AndroidManifest.xml.
 * Aquí se instala el tema y la navegación; los formularios y consultas van en sus archivos.
 */
class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        if (com.agencia.atenas.utils.SesionActual.usuarioId != null)
            com.agencia.atenas.data.red.DatosRemotos.reintentar()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Permite dibujar hasta los bordes. Cada Scaffold aplica el margen del sistema.
        enableEdgeToEdge()
        // setContent inicia Compose. Navegacion decide qué pantalla dibujar según la ruta.
        setContent {
            AgenciaAtenasTheme {
                Column(Modifier.fillMaxSize()) {
                    AvisoConexion()
                    Box(Modifier.weight(1f)) { Navegacion() }
                }
            }
        }
    }
}

