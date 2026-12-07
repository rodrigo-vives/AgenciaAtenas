package com.agencia.atenas.data.red

import com.agencia.atenas.data.red.*

import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

/** Cubre los casos que cambian al unir tablas en la API: null, contacto principal e indicadores. */
class AdaptadoresBackendTest {
    private fun json(valor: String) = JsonParser.parseString(valor).asJsonObject

    /**
     * Qué comprueba: Transforma asignaciones históricas con IDs, usuarios desconocidos, texto ya
     * legible y una gestión normal.
     * Resultado esperado: Los IDs conocidos se muestran como nombres, los desconocidos usan Usuario
     * #ID y no se alteran otros resultados ni el JSON original.
     */
    @Test fun muestraLosResponsablesEnAsignacionesAntiguasSinCambiarOtrosResultados() {
        val usuarios = listOf(
            com.agencia.atenas.data.usuarios.UsuarioEntity(1, "admin", "Supervisor", "", "SUPERVISOR"),
            com.agencia.atenas.data.usuarios.UsuarioEntity(2, "ejecutivo1", "Ejecutivo", "", "EJECUTIVO"))
        val filas = listOf(
            json("""{"id_seguimiento":1,"accion":"Asignación","resultado":"1 → 2"}"""),
            json("""{"id_seguimiento":2,"accion":"Asignación","resultado":"2 → 99"}"""),
            json("""{"id_seguimiento":3,"accion":"Llamar","resultado":"1 → 2"}"""),
            json("""{"id_seguimiento":4,"accion":"Asignación","resultado":"admin → ejecutivo1"}"""))
        filas.forEach { it.addProperty("id_oportunidad", 10); it.addProperty("id_autor", 1) }
        val historial = historialRemoto(filas, usuarios).associateBy { it.seguimiento.id }
        assertEquals("admin → ejecutivo1", historial.getValue(1).resultado)
        assertEquals("ejecutivo1 → Usuario #99", historial.getValue(2).resultado)
        assertEquals("1 → 2", historial.getValue(3).resultado)
        assertEquals("admin → ejecutivo1", historial.getValue(4).resultado)
        assertEquals("1 → 2", filas[0].get("resultado").asString)
    }

    /**
     * Qué comprueba: Lee varias filas de gestiones y activaciones, con indicadores nulos y cero.
     * Resultado esperado: Se seleccionan activaciones en orden reciente y se distinguen ausencia de
     * información y cantidad cero.
     */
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

    /**
     * Qué comprueba: Construye una tarea y la gestión que la resuelve con autores y contactos
     * diferentes.
     * Resultado esperado: El historial mantiene las relaciones originales y muestra el resultado,
     * autor y fecha de la resolución enlazada.
     */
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

    /**
     * Qué comprueba: Deserializa un perfil del backend con un identificador remoto concreto.
     * Resultado esperado: La entidad conserva ese ID y no incorpora una contraseña local inventada.
     */
    @Test fun noConfundeIdsRemotosConLocales() {
        val gson = com.google.gson.Gson()
        val perfil = gson.fromJson("""{"id_usuario":85,"usuario":"admin","nombre":"Supervisor","rol":"SUPERVISOR","activo":1}""", PerfilRemoto::class.java)
        assertEquals(85, perfil.entidad().id)
        assertEquals("", perfil.entidad().passwordHash)
    }

    /**
     * Qué comprueba: Lee del JSON un ID mayor que el máximo de Int.
     * Resultado esperado: Se lanza IllegalArgumentException; @Test(expected=...) indica que esa
     * excepción es el resultado correcto, no un fallo.
     */
    @Test(expected = IllegalArgumentException::class)
    fun noTruncaIdentificadoresFueraDeRango() { json("""{"id":2147483648}""").id("id") }
}
