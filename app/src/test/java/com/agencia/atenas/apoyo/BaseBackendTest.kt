package com.agencia.atenas.apoyo

import android.app.Application
import com.agencia.atenas.data.red.*
import com.agencia.atenas.utils.SesionActual
import com.google.gson.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import retrofit2.Response
import java.io.File
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Apoyo compartido de los tests de ViewModel y Repository.
 * Se ejecutan repositorios reales contra una API simulada: nunca contra MySQL real.
 * JUnit ejecuta @Before antes de CADA @Test y @After después, aunque una comprobación falle.
 * Por eso cada caso comienza con datos nuevos y no depende del orden de los demás.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class BaseBackendTest {
    // Permite limpiar los ViewModels y cancelar sus corrutinas al terminar el caso.
    private val modelos = androidx.lifecycle.ViewModelStore()
    protected fun <T : androidx.lifecycle.ViewModel> conservar(modelo: T): T {
        modelos.put(modelo.toString(), modelo)
        return modelo
    }
    protected lateinit var api: AgenciaApi
    protected lateinit var app: Application
    protected lateinit var directorio: File
    protected var perfil = PerfilRemoto(1, "admin", "Supervisor de prueba", "SUPERVISOR", 1)
    // Un test asigna una excepción para provocar el error que desea demostrar.
    // null significa que el servidor simulado vuelve a responder normalmente.
    protected var falloLectura: Exception? = null
    protected var falloEscritura: Exception? = null
    protected var codigoEstado = 200
    // Estas listas son los datos del servidor ficticio: no son las tablas del proyecto real.
    protected val orgs = mutableListOf<JsonObject>()
    protected val contactos = mutableListOf<JsonObject>()
    protected val ops = mutableListOf<JsonObject>()
    protected val gestiones = mutableListOf<JsonObject>()
    protected val gson = GsonBuilder().serializeNulls().create()
    protected fun json(s: String) = JsonParser.parseString(s).asJsonObject
    protected fun cuerpo(m: Map<String, Any?>) = gson.toJsonTree(m).asJsonObject
    protected fun revisarEscritura() { falloEscritura?.let { throw it } }

    @Before fun prepararBackend() = runBlocking {
        // Sustituye Main de Android por un dispatcher de pruebas, sin emulador.
        Dispatchers.setMain(UnconfinedTestDispatcher())
        directorio = java.nio.file.Files.createTempDirectory("atenas-pruebas-").toFile()
        app = mockk(relaxed = true)
        every { app.filesDir } returns directorio
        api = mockk()
        // MockK intercepta el cliente para evitar llamadas HTTP al backend real.
        mockkObject(ClienteAtenas)
        every { ClienteAtenas.servicio } returns api
        coEvery { ClienteAtenas.autenticarConSesion() } answers { perfil }
        coEvery { ClienteAtenas.autenticar(any(), any()) } answers { perfil }
        perfil = PerfilRemoto(1, "admin", "Supervisor de prueba", "SUPERVISOR", 1)
        SesionActual.iniciar(perfil.entidad(), "Basic prueba")
        orgs.clear(); contactos.clear(); ops.clear(); gestiones.clear()
        orgs += json("""{"id_organizacion":1,"nombre":"Organización demo","tipo":"Fundación","rubro":"Educación","comuna":"Puente Alto","region":"Metropolitana","sitio_web":"https://example.invalid","publico_asociado":"Familias","observaciones":"Demo"}""")
        contactos += json("""{"id_contacto":1,"id_organizacion":1,"nombre":"Contacto demo","cargo":"Coordinación","area":"Eventos","correo":"demo@example.invalid","telefono":"","medio_preferente":"Correo"}""")
        ops += json("""{"id_oportunidad":1,"id_responsable":1,"id_organizacion":1,"id_contacto_principal":1,"nombre_oportunidad":"Feria demo","tipo_oportunidad":"Feria","descripcion":"Descripción","fuente_informacion":"Contacto","fecha_deteccion":"2026-01-01","prioridad":"Alta","potencial_comercial":"Alto","estado":"IDENTIFICADO","fecha_inicio":"2026-12-01","fecha_termino":"2026-12-02","horario":"09:00 a 18:00","ubicacion_general":"Centro","comuna":"Puente Alto","region":"Metropolitana","publico_esperado":"Comunidad","publico_objetivo":"Familias","cantidad_asistentes_estimada":100,"condiciones_participacion":"Coordinación","costos_referenciales":"0","requisitos":"Registro","espacios_disponibles":"Módulo","historial_observaciones":"Observación","fecha_ultima_actualizacion":"2026-01-01 10:00:00"}""")
        // coEvery simula funciones suspendidas. answers calcula la respuesta en cada llamada.
        // any() acepta cualquier argumento; secondArg() lee el segundo argumento recibido.
        coEvery { api.usuarios(any()) } answers { Response.success(listOf(perfil, PerfilRemoto(2,"ejecutivo1","Ejecutivo","EJECUTIVO",1))) }
        coEvery { api.organizaciones(any()) } answers { Response.success(orgs.toList()) }
        coEvery { api.contactos(any()) } answers { Response.success(contactos.toList()) }
        coEvery { api.oportunidades(any()) } answers { falloLectura?.let { throw it }; Response.success(ops.toList()) }
        coEvery { api.oportunidad(any(), any()) } answers { Response.success(ops.first { it.id("id_oportunidad") == secondArg<Int>() }) }
        coEvery { api.seguimientos(any(), any()) } answers { Response.success(gestiones.filter { it.id("id_oportunidad") == secondArg<Int>() }) }
        coEvery { api.crearOrganizacion(any(), any()) } answers {
            revisarEscritura(); val j=cuerpo(secondArg()); j.addProperty("id_organizacion",orgs.size+1);orgs+=j
            Response.success(mapOf("id_organizacion" to orgs.size))
        }
        coEvery { api.crearContacto(any(), any()) } answers {
            revisarEscritura();val j=cuerpo(secondArg());j.addProperty("id_contacto",contactos.size+1);contactos+=j
            Response.success(mapOf("id_contacto" to contactos.size))
        }
        coEvery { api.crearOportunidad(any(), any()) } answers {
            revisarEscritura();val j=cuerpo(secondArg());j.addProperty("id_oportunidad",ops.size+1);j.addProperty("id_responsable",perfil.id);j.addProperty("estado","IDENTIFICADO");ops+=j
            Response.success(mapOf("id_oportunidad" to ops.size))
        }
        coEvery { api.editarOportunidad(any(), any(), any()) } answers {
            revisarEscritura();val id=secondArg<Int>();val j=ops.first { it.id("id_oportunidad")==id };cuerpo(thirdArg()).entrySet().forEach { j.add(it.key,it.value) }
            Response.success(mapOf("id_oportunidad" to id))
        }
        coEvery { api.estado(any(), any(), any()) } answers {
            revisarEscritura()
            if(codigoEstado!=200) Response.error(codigoEstado,"""{"error":"Cambio no permitido"}""".toResponseBody("application/json".toMediaType()))
            else {ops.first {it.id("id_oportunidad")==secondArg<Int>()}.addProperty("estado",thirdArg<Map<String,String>>()["estado"]);Response.success(JsonObject())}
        }
        coEvery { api.asignar(any(), any(), any()) } answers {
            revisarEscritura();ops.first {it.id("id_oportunidad")==secondArg<Int>()}.addProperty("id_responsable",thirdArg<Map<String,Int>>()["id_responsable"]);Response.success(JsonObject())
        }
        coEvery { api.registrar(any(), any(), any()) } answers {
            revisarEscritura();val id=secondArg<Int>();val m=thirdArg<Map<String,Any?>>()
            val j=cuerpo(m);j.addProperty("id_seguimiento",gestiones.size+1);j.addProperty("id_oportunidad",id);j.addProperty("id_autor",perfil.id);j.addProperty("id_contacto",1);j.addProperty("fecha_hora","2026-01-02 10:00:00")
            (m["pendiente_id"] as? Int)?.let { pid -> gestiones.first {it.id("id_seguimiento")==pid}.addProperty("resuelta_por_id",gestiones.size+1) }
            gestiones+=j
            if(m["tipo_registro"]=="ACTIVACION") ops.first{it.id("id_oportunidad")==id}.addProperty("estado","ACTIVACION_REALIZADA")
            Response.success(mapOf("id_seguimiento" to gestiones.size))
        }
        // Publica los datos iniciales que observarán los ViewModels mediante StateFlow.
        DatosRemotos.actualizar()
        Unit
    }

    @After fun terminarBackend() {
        modelos.clear()
        SesionActual.cerrar()
        // Retira las simulaciones para que no se filtren al siguiente @Test.
        unmockkAll()
        Dispatchers.resetMain()
        // Solo se eliminan archivos de la carpeta temporal creada por esta prueba.
        val raiz = java.io.File(checkNotNull(System.getProperty("java.io.tmpdir"))).canonicalFile.toPath()
        check(directorio.canonicalFile.toPath().startsWith(raiz) && directorio.name.startsWith("atenas-pruebas-"))
        directorio.deleteRecursively()
    }
    protected suspend fun recargar() { DatosRemotos.actualizar() }
}
