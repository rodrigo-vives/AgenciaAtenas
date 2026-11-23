package com.agencia.atenas.data.ubicaciones

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class UbicacionesIncompletasTest {
    private class Api(val respuesta:RespuestaUbicacionesDto):UbicacionesApi {
        override suspend fun obtenerRegiones(filtro:String,campos:String,geometria:Boolean,formato:String)=respuesta
    }
    @Test fun rechazaAtributosAusentesNulosOVaciosSinPublicarListasParciales()=runBlocking {
        val correcto=AtributosComunaDto("13","Metropolitana","13101","Santiago")
        val respuestas=listOf(RespuestaUbicacionesDto(),RespuestaUbicacionesDto(features=listOf(ComunaExternaDto(null))))+
            listOf(correcto.copy(codigoRegion=null),correcto.copy(codigoRegion=" "),
                correcto.copy(region=null),correcto.copy(region=" "),correcto.copy(comuna=null),correcto.copy(comuna=" "))
                .map{RespuestaUbicacionesDto(features=listOf(ComunaExternaDto(correcto),ComunaExternaDto(it)))}
        for(respuesta in respuestas) {
            try {UbicacionesRepository(Api(respuesta)).obtener();fail("La respuesta incompleta debe rechazarse")}
            catch(_:IllegalArgumentException){ /* Error esperado, incluso si había una fila válida. */ }
        }
    }

    @Test fun codigoNoNumericoSeConservaYSeOrdenaDespuesDeLosNumericos()=runBlocking {
        val respuesta=RespuestaUbicacionesDto(features=listOf(
            ComunaExternaDto(AtributosComunaDto("X","Otra región","X1","Comuna demo")),
            ComunaExternaDto(AtributosComunaDto("13","Metropolitana","13101","Santiago"))))
        val resultado=UbicacionesRepository(Api(respuesta)).obtener()
        assertEquals(listOf("13","X"),resultado.map{it.codigo})
        assertEquals(listOf("Comuna demo"),resultado.last().comunas)
    }
}
