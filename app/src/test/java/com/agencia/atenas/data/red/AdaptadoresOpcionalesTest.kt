package com.agencia.atenas.data.red

import com.agencia.atenas.apoyo.BaseBackendTest
import org.junit.Assert.*
import org.junit.Test

class AdaptadoresOpcionalesTest : BaseBackendTest() {
    /**
     * Qué comprueba: Lee una oportunidad sin organización ni contacto y sin usuario relacionado
     * disponible.
     * Resultado esperado: Mantiene relaciones nulas y textos vacíos, con una etiqueta de usuario
     * desconocido en vez de inventar datos.
     */
    @Test fun detalleSinRelacionesNoInventaEtiquetasNiContactos() {
        val fila=ops.single().deepCopy()
        fila.add("id_organizacion",com.google.gson.JsonNull.INSTANCE)
        fila.add("id_contacto_principal",com.google.gson.JsonNull.INSTANCE)
        val detalle=fila.detalle(emptyList(),emptyList(),emptyList())
        assertNull(detalle.organizacionId)
        assertNull(detalle.contactoId)
        assertEquals("Usuario #1",detalle.responsable)
        assertEquals("",detalle.nombreOrganizacion)
        assertEquals("",detalle.tipoOrganizacion)
        assertEquals("",detalle.rubroOrganizacion)
        assertEquals("",detalle.nombreContacto)
        assertEquals("",detalle.cargoContacto)
        assertEquals("",detalle.areaContacto)
        assertEquals("",detalle.correoContacto)
        assertEquals("",detalle.telefonoContacto)
        assertEquals("",detalle.medioContactoPreferente)
    }

    /**
     * Qué comprueba: Proporciona usuarios, organizaciones y contactos con otra fila al principio de
     * cada lista.
     * Resultado esperado: El adaptador encuentra las relaciones por ID, no tomando simplemente el
     * primer elemento.
     */
    @Test fun detalleBuscaPorIdAunqueLaPrimeraRelacionNoCoincida() {
        val org=orgs.single().organizacion()
        val contacto=contactos.single().contacto()
        val usuario=perfil.entidad()
        val detalle=ops.single().detalle(listOf(usuario.copy(id=9),usuario),
            listOf(org.copy(id=9),org),listOf(contacto.copy(id=9),contacto))
        assertEquals("Organización demo",detalle.nombreOrganizacion)
        assertEquals("Contacto demo",detalle.nombreContacto)
        assertEquals("admin",detalle.responsable)
    }

    /**
     * Qué comprueba: Lee valores JSON ausentes, nulos, extremos de Int y números fuera de rango.
     * Resultado esperado: Respeta vacíos y nulos, admite los límites y rechaza IDs obligatorios
     * ausentes o números que desbordarían Int.
     */
    @Test fun clavesAusentesNulasYLimitesNumericosSeDistinguen() {
        val fila=json("""{"nulo":null,"minimo":-2147483648,"maximo":2147483647,"fuera":-2147483649}""")
        assertEquals("",fila.texto("nulo"))
        assertEquals("",fila.texto("ausente"))
        assertNull(fila.numero("ausente"));assertNull(fila.numero("nulo"))
        assertEquals(Int.MIN_VALUE,fila.numero("minimo"))
        assertEquals(Int.MAX_VALUE,fila.numero("maximo"))
        try {fila.id("ausente");fail("Un ID obligatorio no puede faltar")}
        catch(e:IllegalArgumentException){assertEquals("Falta ausente en la respuesta",e.message)}
        try {fila.numero("fuera");fail("No se debe truncar el número")}
        catch(e:IllegalArgumentException){assertTrue(e.message!!.contains("fuera del rango"))}
    }
}
