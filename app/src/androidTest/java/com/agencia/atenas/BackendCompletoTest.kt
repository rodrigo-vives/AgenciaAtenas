package com.agencia.atenas

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.agencia.atenas.data.catalogos.CatalogoRepository
import com.agencia.atenas.data.oportunidades.*
import com.agencia.atenas.data.usuarios.UsuarioRepository
import com.agencia.atenas.data.red.*
import com.agencia.atenas.ui.oportunidades.resultado.ResultadoUiState
import com.agencia.atenas.utils.SesionActual
import com.agencia.atenas.utils.validacion.Fechas
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Credentials
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba de integración opcional. Crea registros identificados como Prueba API en SQL.
 * Solo se ejecuta con el argumento backend=true y las cuentas ficticias de desarrollo.
 */
@RunWith(AndroidJUnit4::class)
class BackendCompletoTest {
    @Test fun recorridoCompletoEnServidor() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("backend") == "true")
        val usuarios = UsuarioRepository()
        suspend fun entrar(login: String) {
            SesionActual.cerrar()
            val cuenta = requireNotNull(usuarios.autenticarEnBackend(login, "1234"))
            SesionActual.iniciar(cuenta, Credentials.basic(login, "1234", Charsets.UTF_8))
            DatosRemotos.actualizar()
        }
        try {
            entrar("admin")
            val adminId = requireNotNull(SesionActual.usuarioId)
            val ejecutivo = usuarios.ejecutivos().first().first { it.usuario == "ejecutivo1" }
            val marca = "Prueba API ${System.currentTimeMillis()}"
            val catalogos = CatalogoRepository()
            val repo = OportunidadRepository()
            catalogos.guardarOrganizacion(marca, "Fundación", "Prueba", "Santiago", "Metropolitana", "https://example.invalid", "Comunidad", "Validación de conexión")
            val org = catalogos.organizaciones().first().first { it.nombre == marca }
            catalogos.guardarContacto(org.id, "$marca A", "Coordinación", "Comercial", "demo@example.invalid", "", "Correo")
            catalogos.guardarContacto(org.id, "$marca B", "Dirección", "Eventos", "otro@example.invalid", "", "Correo")
            val contactos = catalogos.contactos().first().filter { it.organizacionId == org.id }
            val hoy = Fechas.hoy()
            val original = GestionOportunidadEntity(nombreOportunidad = marca, tipoOportunidad = "Feria", descripcion = "Conexión completa",
                fuenteInformacion = "Prueba", fechaDeteccion = hoy, prioridad = "Alta", potencialComercial = "Alto",
                fechaInicio = hoy, fechaTermino = hoy, horario = "09:00 a 18:00", comuna = "Santiago", region = "Metropolitana",
                publicoEsperado = "Comunidad", cantidadAsistentes = 100, condicionesParticipacion = "Coordinación previa", costosReferenciales = "0",
                historialObservaciones = "Registro inicial", ubicacionGeneral = "Centro de prueba", publicoObjetivo = "Familias", requisitos = "Inscripción",
                espaciosDisponibles = "Un módulo", fechaUltimaActualizacion = Fechas.ahora(), responsableId = adminId, organizacionId = org.id)
            val id = repo.guardar(original, contactos[0].id)
            val leida = repo.obtener(id)
            assertEquals(original.copy(id = id, fechaUltimaActualizacion = leida.fechaUltimaActualizacion), leida.oportunidad)
            assertEquals(contactos[0].id, leida.contactoId)
            assertEquals(org.nombre, leida.nombreOrganizacion)
            assertTrue(repo.sinSeguimiento().first().any { it.id == id })
            repo.asignar(id, ejecutivo.id)
            // Asignar no cuenta como gestión comercial.
            assertTrue(repo.sinSeguimiento().first().any { it.id == id })
            entrar("ejecutivo1")
            assertTrue(repo.observar().first().any { it.id == id })
            val tarea = repo.registrar(SeguimientoEntity(oportunidadId = id, responsableId = ejecutivo.id, fechaHora = Fechas.ahora(),
                accion = "Llamar", resultado = "Contactado", proximaAccion = "Enviar propuesta", fechaProxima = hoy, observaciones = "Seguimiento de prueba"))
            assertTrue(repo.recordatorios().first().any { it.seguimientoId == tarea })
            repo.guardar(repo.obtener(id).oportunidad.copy(descripcion = "Edición desde la API"), contactos[1].id)
            assertEquals(contactos[0].id, repo.seguimientos(id).first().first { it.seguimiento.id == tarea }.seguimiento.contactoId)
            val resolucion = repo.registrar(SeguimientoEntity(oportunidadId = id, responsableId = ejecutivo.id, fechaHora = Fechas.ahora(),
                accion = "Enviar propuesta", resultado = "Enviada", proximaAccion = "", fechaProxima = "", observaciones = "Resuelto"), tarea)
            assertEquals(resolucion, repo.seguimientos(id).first().first { it.seguimiento.id == tarea }.seguimiento.resueltaPorId)
            assertFalse(repo.recordatorios().first().any { it.seguimientoId == tarea })
            repo.cambiarEstado(id, EstadoOportunidad.EN_ESPERA)
            var rechazado = false
            try { repo.cambiarEstado(id, EstadoOportunidad.CONFIRMADO) } catch (_: IllegalStateException) { rechazado = true }
            assertTrue("Un ejecutivo no debe confirmar", rechazado)
            assertTrue(repo.historialContacto(contactos[0].id).first().any { it.seguimiento.id == tarea })
            assertTrue(repo.historialOrganizacion(org.id).first().any { it.seguimiento.id == resolucion })
            entrar("ejecutivo2")
            assertFalse(repo.observar().first().any { it.id == id })
            rechazado = false
            try { repo.obtener(id) } catch (_: IllegalStateException) { rechazado = true }
            assertTrue("Otra cuenta no puede consultar la oportunidad", rechazado)
            entrar("admin")
            repo.cambiarEstado(id, EstadoOportunidad.CONFIRMADO)
            repo.guardarResultado(id, ResultadoUiState(fechaRealizacion = Fechas.visible(hoy), evaluacion = "Resultado prueba 1", asistentes = "10", contactosGenerados = "0", aprendizajes = "Validación"))
            repo.guardarResultado(id, ResultadoUiState(fechaRealizacion = Fechas.visible(hoy), evaluacion = "Resultado prueba 2", observaciones = "Se conserva el anterior"))
            val resultados = repo.resultados(id).first()
            assertEquals(2, resultados.size)
            assertNull(resultados.first().indicadores.asistentes)
            assertEquals(0, resultados.last().indicadores.contactosGenerados)
            assertEquals(EstadoOportunidad.ACTIVACION_REALIZADA, repo.obtener(id).estado)
            assertEquals(contactos[1].id, repo.seguimientos(id).first().first { it.seguimiento.id == resolucion }.seguimiento.contactoId)
            repo.cambiarEstado(id, EstadoOportunidad.CERRADO)
            assertEquals(EstadoOportunidad.CERRADO, repo.obtener(id).estado)
            println("BACKEND_COMPLETO_OK oportunidad=$id organizacion=${org.id} marca=$marca")
        } finally { SesionActual.cerrar() }
    }
    @Test fun fotosLocalesSeCompartenSinGuardarlasEnSql() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("backend") == "true")
        val cuenta = requireNotNull(UsuarioRepository().autenticarEnBackend("admin", "1234"))
        SesionActual.iniciar(cuenta, Credentials.basic("admin", "1234", Charsets.UTF_8))
        var ruta: String? = null
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fotos = com.agencia.atenas.data.evidencias.EvidenciaRepository(context)
        val id = DatosRemotos.actualizar().oportunidades.first().id
        try {
            val cantidad = fotos.listar(id).size
            ruta = fotos.preparar(id)
            val archivo = java.io.File(ruta)
            assertTrue(archivo.absolutePath.contains("evidencias_backend"))
            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.evidencias", archivo)
            assertEquals("content", uri.scheme)
            assertTrue(uri.toString().contains("fotos_backend"))
            fotos.finalizar(id, ruta, false)
            ruta = null
            assertEquals(cantidad, fotos.listar(id).size)
        } finally {
            ruta?.let { fotos.finalizar(id, it, false) }
            SesionActual.cerrar()
        }
    }

}
