package com.agencia.atenas.ui.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import com.agencia.atenas.R
import com.agencia.atenas.ui.componentes.IconoMarca
import com.agencia.atenas.ui.theme.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.ui.catalogos.CatalogoScreen
import com.agencia.atenas.ui.oportunidades.formulario.CrearScreen
import com.agencia.atenas.ui.oportunidades.detalle.DetalleScreen
import com.agencia.atenas.ui.catalogos.HistorialCatalogoScreen
import com.agencia.atenas.ui.inicio.InicioScreen
import com.agencia.atenas.ui.oportunidades.lista.ListaScreen
import com.agencia.atenas.ui.oportunidades.resultado.ResultadoScreen
import com.agencia.atenas.ui.oportunidades.detalle.SeguimientoScreen
import com.agencia.atenas.ui.inicio.SupervisorScreen
import com.agencia.atenas.ui.login.LoginScreen
import com.agencia.atenas.ui.perfil.PerfilScreen

/**
 * Mapa de destinos, como en el PPT 03. Cada Screen recibe callbacks (funciones),
 * no el controlador completo. Así muestra botones sin decidir rutas por su cuenta.
 * Los destinos con {id} consultan Room por esa clave: no transportan registros completos.
 */
@Composable
fun Navegacion() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    var catalogoEnEdicion by remember { mutableStateOf(false) }
    val principales = listOf("inicio", "lista", "organizaciones", "contactos")
    val irPrincipal: (String) -> Unit = { destino ->
        navController.navigate(destino) {
            popUpTo("inicio") { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val salir: () -> Unit = {
        SesionActual.cerrar()
        navController.navigate("login") {
            // Retira las pantallas protegidas: Atrás no debe recuperar una sesión cerrada.
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val volver: () -> Unit = {
        navController.popBackStack()
        // popBackStack devuelve Boolean; este callback solo comunica una acción (Unit).
        Unit
    }

    TemaMarca {
    Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0), bottomBar = {
        if (rutaActual in principales && !catalogoEnEdicion) {
            NavigationBar(containerColor = FondoTarjeta, contentColor = TextoPrincipal) {
                val etiquetas = listOf("Inicio", "Oportunidades", "Organizaciones", "Contactos")
                val iconos = listOf(R.drawable.ic_marca_inicio, R.drawable.ic_inicio_maletin,
                    R.drawable.ic_inicio_edificio, R.drawable.ic_inicio_contactos)
                principales.forEachIndexed { indice, ruta ->
                    NavigationBarItem(selected = rutaActual == ruta, onClick = { irPrincipal(ruta) },
                        icon = { IconoMarca(iconos[indice]) },
                        label = { Text(etiquetas[indice], style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = ColorPrincipal,
                            selectedTextColor = ColorPrincipal, indicatorColor = FondoDestacadoSuave,
                            unselectedIconColor = TextoSecundario, unselectedTextColor = TextoSecundario))
                }
            }
        }
    }) { espacio ->
    NavHost(navController = navController, startDestination = "login", modifier = Modifier.padding(espacio).consumeWindowInsets(espacio)) {
        composable("login") {
            LoginScreen(onLoginExitoso = {
                navController.navigate("inicio") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("inicio") {
            InicioScreen(
                onLista = { irPrincipal("lista") },
                onPerfil = { navController.navigate("perfil") },
                onOrganizaciones = { irPrincipal("organizaciones") },
                onContactos = { irPrincipal("contactos") },
                onSupervisor = { navController.navigate("supervisor") },
                onSalir = salir,
                onSeguimiento = { oportunidadId, pendienteId ->
                    navController.navigate("seguimiento/$oportunidadId?pendienteId=$pendienteId")
                },
                onDetalle = { id -> navController.navigate("detalle/$id") }
            )
        }
        composable("perfil") { PerfilScreen(onVolver = volver, onCerrarSesion = salir) }
        composable("lista") {
            ListaScreen(
                onIrACrear = { navController.navigate("crear") },
                onIrADetalle = { id -> navController.navigate("detalle/$id") },
                onCerrarSesion = salir,
                onEditar = { navController.navigate("editar/$it") },
                onSeguimiento = { navController.navigate("seguimiento/$it") },
                onVolver = volver,
                onPerfil = { navController.navigate("perfil") }
            )
        }
        composable("crear") {
            CrearScreen(
                onVolver = volver,
                onGuardado = { id ->
                    // Este evento llega después del guardado. Se reemplaza el formulario
                    // por el detalle para que Atrás no vuelva a crear la misma oportunidad.
                    navController.navigate("detalle/$id") {
                        popUpTo("crear") { inclusive = true }
                    }
                }
            )
        }
        composable("editar/{id}") { entrada ->
            // Los argumentos de estas rutas son texto; no se fuerza una conversión con !!.
            val id = entrada.arguments?.getString("id")?.toIntOrNull()
            if (id != null) {
                CrearScreen(id = id, onVolver = volver, onGuardado = { volver() })
            }
        }
        composable("detalle/{id}") { entrada ->
            val id = entrada.arguments?.getString("id")?.toIntOrNull()
            if (id != null) {
                DetalleScreen(
                    id = id,
                    onVolver = volver,
                    onEditar = { navController.navigate("editar/$id") },
                    onResultado = { navController.navigate("resultado/$id") },
                    onSeguimiento = { navController.navigate("seguimiento/$id") }
                )
            }
        }
        // Dos rutas reutilizan el formulario de catálogo, con responsabilidades iguales.
        composable("organizaciones") {
            CatalogoScreen(esContacto = false, onVolver = volver,
                onPerfil = { navController.navigate("perfil") }, onFormularioVisible = { catalogoEnEdicion = it },
                onHistorial = { id -> navController.navigate("historialOrganizacion/$id") })
        }
        composable("contactos") {
            CatalogoScreen(esContacto = true, onVolver = volver,
                onPerfil = { navController.navigate("perfil") }, onFormularioVisible = { catalogoEnEdicion = it },
                onHistorial = { id -> navController.navigate("historialContacto/$id") })
        }
        composable(
            route = "seguimiento/{id}?pendienteId={pendienteId}",
            arguments = listOf(navArgument("pendienteId") {
                type = NavType.IntType
                defaultValue = 0
            })
        ) { entrada ->
            val id = entrada.arguments?.getString("id")?.toIntOrNull()
            val pendienteId = entrada.arguments?.getInt("pendienteId") ?: 0
            if (id != null) {
                // El parámetro opcional distingue gestión libre de una tarea a completar.
                SeguimientoScreen(id = id, onVolver = volver, pendienteInicialId = pendienteId)
            }
        }
        composable("resultado/{id}") { entrada ->
            entrada.arguments?.getString("id")?.toIntOrNull()?.let { id ->
                ResultadoScreen(id = id, onVolver = volver)
            }
        }
        composable("historialContacto/{id}") { entrada ->
            entrada.arguments?.getString("id")?.toIntOrNull()?.let { id ->
                HistorialCatalogoScreen(id, true, volver, onDetalle = { navController.navigate("detalle/$it") })
            }
        }
        composable("historialOrganizacion/{id}") { entrada ->
            entrada.arguments?.getString("id")?.toIntOrNull()?.let { id ->
                HistorialCatalogoScreen(id, false, volver, onDetalle = { navController.navigate("detalle/$it") })
            }
        }
        composable("supervisor") {
            SupervisorScreen(
                onVolver = volver,
                onDetalle = { id -> navController.navigate("detalle/$id") }
            )
        }
    }
    }
    }
}
