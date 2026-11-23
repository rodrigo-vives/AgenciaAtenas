package com.agencia.atenas.data.red

import com.agencia.atenas.data.red.*

import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

/** Cubre los casos que cambian al unir tablas en la API: null, contacto principal e indicadores. */
class AdaptadoresBackendTest {
    private fun json(valor: String) = JsonParser.parseString(valor).asJsonObject

    @Test fun conservaNulosYCantidadCeroEnResultadosMultiples() {
        val filas = listOf(
            json("""{"id_seguimiento":8,"id_oportunidad":2,"id_autor":1,"tipo_registro":"ACTIVACION","fecha_realizacion":"2026-11-20","asistentes":null,"contactos_generados":0,"resultado":"Primera evaluación"}"""),
            json("""{"id_seguimiento":9,"id_oportunidad":2,"id_autor":1,"tipo_registro":"ACTIVACION","fecha_realizacion":"2026-11-20","asistentes":12,"resultado":"Segunda evaluación"}"""),
            json("""{"id_seguimiento":10,"tipo_registro":"GESTION"}"""))
        val resultados = resultadosRemotos(filas, emptyList())
        assertEquals(2, resultados.size)
        assertEquals("Segunda evaluación", resultados[0].evaluacion)
        assertNull(resultados[1].indicadores.asistentes)
        assertEquals(0, resultados[1].indicadores.contactosGenerados)
    }

    @Test fun mantieneAutorContactoYResolucionDelHistorial() {
        val filas = listOf(
            json("""{"id_seguimiento":1,"id_oportunidad":2,"id_autor":3,"id_contacto":7,"fecha_hora":"2026-11-19 10:00:00","proxima_accion":"Enviar correo","fecha_proxima":"2026-11-20","resuelta_por_id":2}"""),
            json("""{"id_seguimiento":2,"id_oportunidad":2,"id_autor":4,"id_contacto":8,"fecha_hora":"2026-11-20 11:00:00","accion":"Enviar correo","resultado":"Enviado"}"""))
        val tarea = historialRemoto(filas, emptyList()).last()
        assertEquals(3, tarea.seguimiento.responsableId)
        assertEquals(7, tarea.seguimiento.contactoId)
        assertEquals("Enviado", tarea.resultadoResolucion)
        assertEquals("Usuario #4", tarea.autorResolucion)
        assertEquals("2026-11-20 11:00:00", tarea.fechaResolucion)
    }

    @Test fun noConfundeIdsRemotosConLocales() {
        val gson = com.google.gson.Gson()
        val perfil = gson.fromJson("""{"id_usuario":85,"usuario":"admin","nombre":"Supervisor","rol":"SUPERVISOR","activo":1}""", PerfilRemoto::class.java)
        assertEquals(85, perfil.entidad().id)
        assertEquals("", perfil.entidad().passwordHash)
    }

    @Test(expected = IllegalArgumentException::class)
    fun noTruncaIdentificadoresFueraDeRango() { json("""{"id":2147483648}""").id("id") }
}
