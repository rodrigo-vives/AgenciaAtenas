package com.agencia.atenas.utils.fechas

import com.agencia.atenas.utils.fechas.intervaloCalendario
import java.util.TimeZone
import org.junit.Assert.*
import org.junit.Test

/** Prueba la conversión real de fechas sin depender de tener Calendar instalado. */
class FechasCalendarioTest {
    private val utc = TimeZone.getTimeZone("UTC")

    /**
     * Qué comprueba: Construye un evento de día completo con fecha inicial y sin término.
     * Resultado esperado: El intervalo se marca como todo el día y dura exactamente 24 horas.
     */
    @Test fun diaCompletoSinTerminoIncluyeUnDia() {
        val intervalo = intervaloCalendario("2026-10-17", "", "", utc)
        assertTrue(intervalo.todoElDia)
        assertEquals(24 * 60 * 60 * 1000L, intervalo.termino - intervalo.inicio)
    }

    /**
     * Qué comprueba: Construye un evento de varios días completos que cruza año nuevo.
     * Resultado esperado: El límite final se calcula de forma exclusiva y el intervalo incluye todos
     * los días solicitados.
     */
    @Test fun terminoDeDiaCompletoEsExclusivo() {
        val intervalo = intervaloCalendario("2026-12-31", "2027-01-02", "", utc)
        assertEquals(3 * 24 * 60 * 60 * 1000L, intervalo.termino - intervalo.inicio)
    }

    /**
     * Qué comprueba: Compara el mismo evento expresado en GMT-03:00 y en UTC.
     * Resultado esperado: Ambas expresiones producen los mismos instantes y el evento no se marca
     * como todo el día.
     */
    @Test fun respetaHorasYLaZonaHoraria() {
        val local = intervaloCalendario("2026-10-17", "", "09:00 a 18:00", TimeZone.getTimeZone("GMT-03:00"))
        val referencia = intervaloCalendario("2026-10-17", "", "12:00 a 21:00", utc)
        assertFalse(local.todoElDia)
        assertEquals(referencia.inicio, local.inicio)
        assertEquals(referencia.termino, local.termino)
    }

    /**
     * Qué comprueba: Define un evento de 23:00 a 01:00 con término al día siguiente.
     * Resultado esperado: El intervalo es válido y dura dos horas.
     */
    @Test fun permiteUnEventoQueCruzaMedianocheConFechaFinal() {
        val intervalo = intervaloCalendario("2026-10-17", "2026-10-18", "23:00 a 01:00", utc)
        assertEquals(2 * 60 * 60 * 1000L, intervalo.termino - intervalo.inicio)
    }

    /**
     * Qué comprueba: Intenta construir intervalos con fechas inexistentes, vacías o con otro formato.
     * Resultado esperado: Se lanza una excepción para cada fecha inválida en lugar de corregirla
     * silenciosamente.
     */
    @Test fun rechazaFechasImposiblesYFormatosDistintos() {
        listOf("2026-02-30", "17/10/2026", "", "2026-13-01").forEach { fecha ->
            assertThrows(Exception::class.java) { intervaloCalendario(fecha, "", "", utc) }
        }
    }

    /**
     * Qué comprueba: Prueba una fecha final anterior, horas fuera de rango, formato incorrecto y
     * horario no creciente sin cambio de día.
     * Resultado esperado: Los intervalos inválidos se rechazan mediante excepciones.
     */
    @Test fun rechazaTerminoAnteriorOHorasIncorrectas() {
        assertThrows(Exception::class.java) { intervaloCalendario("2026-10-17", "2026-10-16", "", utc) }
        listOf("18:00 a 09:00", "09:00 a 09:00", "25:00 a 26:00", "9 a 18").forEach { horario ->
            assertThrows(Exception::class.java) { intervaloCalendario("2026-10-17", "", horario, utc) }
        }
    }
}
