package com.agencia.atenas.utils.validacion

import com.agencia.atenas.ui.oportunidades.formulario.CrearUiState
import org.junit.Assert.*
import org.junit.Test

class ValidarOportunidadLimitesTest {
    private fun valido()=CrearUiState(nombreOportunidad="Feria",tipoOportunidad="Feria",
        fechaDeteccion="01/01/2026",fechaInicio="01/12/2026",comuna="Santiago",
        region="Metropolitana",publicoEsperado="Familias")

    /**
     * Qué comprueba: Combina nombre y descripción excesivos, prioridad desconocida y fecha imposible;
     * luego usa las longitudes máximas válidas.
     * Resultado esperado: Los campos incorrectos se señalan y los límites exactos permitidos se
     * aceptan.
     */
    @Test fun rechazaNombreLargoPrioridadDesconocidaYTextoExcesivo() {
        val errores=validarOportunidad(valido().copy(nombreOportunidad="a".repeat(121),
            descripcion="a".repeat(2001),prioridad="Urgente",fechaDeteccion="31/02/2026"))
        assertTrue(errores.keys.containsAll(listOf("nombreOportunidad","descripcion","prioridad","fechaDeteccion")))
        assertTrue(validarOportunidad(valido().copy(nombreOportunidad="a".repeat(120),descripcion="a".repeat(2000))).isEmpty())
    }

    /**
     * Qué comprueba: Recorre costos no numéricos, negativos, NaN e infinitos y costos válidos con
     * cero, coma o punto decimal.
     * Resultado esperado: Solo los formatos y valores admitidos superan la validación del costo.
     */
    @Test fun costosRechazanTextoNegativosEInfinitosPeroAceptanCeroYComa() {
        for(costo in listOf("abc","-1","NaN","Infinity")) {
            assertTrue(costo,validarOportunidad(valido().copy(costosReferenciales=costo)).containsKey("costosReferenciales"))
        }
        for(costo in listOf("0","10,50","10.50")) {
            assertFalse(costo,validarOportunidad(valido().copy(costosReferenciales=costo)).containsKey("costosReferenciales"))
        }
    }

    /**
     * Qué comprueba: Prueba horarios incompletos, fuera de rango, iguales e invertidos, además de
     * intervalos válidos de uno o dos días.
     * Resultado esperado: Se rechazan formatos y órdenes inválidos y se acepta cruzar medianoche con
     * fecha final posterior.
     */
    @Test fun horarioCompruebaFormatoYOrdenSegunSiCruzaDeDia() {
        for(horario in listOf("09:00","25:00 a 26:00","18:00 a 09:00","09:00 a 09:00")) {
            assertTrue(horario,validarOportunidad(valido().copy(horario=horario)).containsKey("horario"))
        }
        assertFalse(validarOportunidad(valido().copy(horario="09:00 a 18:00")).containsKey("horario"))
        assertFalse(validarOportunidad(valido().copy(horario="18:00 a 09:00",fechaTermino="02/12/2026")).containsKey("horario"))
        assertTrue(validarOportunidad(valido().copy(fechaTermino="30/11/2026")).containsKey("fechaTermino"))
    }

    /**
     * Qué comprueba: Prueba asistentes negativos, no numéricos y desbordados, valores válidos y datos
     * de contacto incorrectos.
     * Resultado esperado: Se admiten cantidad vacía, cero y máximo de Int; los demás valores y
     * formatos inválidos se marcan.
     */
    @Test fun cantidadesYContactoCompruebanValoresLimite() {
        for(cantidad in listOf("-1","abc","2147483648")) {
            assertTrue(validarOportunidad(valido().copy(cantidadAsistentes=cantidad)).containsKey("cantidadAsistentes"))
        }
        for(cantidad in listOf("","0","2147483647")) {
            assertFalse(validarOportunidad(valido().copy(cantidadAsistentes=cantidad)).containsKey("cantidadAsistentes"))
        }
        val errores=validarOportunidad(valido().copy(correoContacto="sin-arroba",telefonoContacto="abc"))
        assertTrue(errores.containsKey("correoContacto"));assertTrue(errores.containsKey("telefonoContacto"))
    }

    /**
     * Qué comprueba: Recorre teléfonos válidos e inválidos por longitud o caracteres y comprueba una
     * fecha imposible.
     * Resultado esperado: Se permiten los formatos de teléfono previstos y la fecha imposible no se
     * convierte a una fecha real.
     */
    @Test fun telefonoAceptaSoloCaracteresPermitidosYEntreOchoYQuinceDigitos() {
        for(telefono in listOf("12345678","123456789012345","+56 (9) 1234-5678","")) assertTrue(telefono,validarTelefono(telefono))
        for(telefono in listOf("1234567","1234567890123456","1234567a","12345678!")) assertFalse(telefono,validarTelefono(telefono))
        assertEquals("2026-02-30",Fechas.visible("2026-02-30"))
        assertNull(Fechas.aIso("30/02/2026"))
    }
}
