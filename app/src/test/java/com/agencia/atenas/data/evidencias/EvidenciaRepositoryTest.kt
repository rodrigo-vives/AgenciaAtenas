package com.agencia.atenas.data.evidencias

import com.agencia.atenas.apoyo.BaseBackendTest
import com.agencia.atenas.data.evidencias.EvidenciaRepository
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class EvidenciaRepositoryTest : BaseBackendTest() {
    @Test fun repositorioConfirmaFotosYCancelaArchivosPendientes() = runBlocking {
        val repo=EvidenciaRepository(app)
        assertTrue(repo.listar(1).isEmpty())
        val cancelada=repo.preparar(1)
        assertTrue(File(cancelada).exists())
        repo.finalizar(1,cancelada,false)
        assertFalse(File(cancelada).exists())
        val ruta=repo.preparar(1);File(ruta).writeBytes(byteArrayOf(1,2,3))
        assertTrue(repo.listar(1).isEmpty())
        repo.finalizar(1,ruta,true)
        assertFalse(File(ruta).exists())
        val foto=repo.listar(1).single()
        assertTrue(foto.endsWith(".jpg"))
        assertArrayEquals(byteArrayOf(1,2,3),File(foto).readBytes())
        val otraInstancia=EvidenciaRepository(app)
        assertEquals(listOf(foto),otraInstancia.listar(1))
    }


    @Test fun repositorioRechazaCapturaVaciaYUnaRutaAjena() = runBlocking {
        val repo=EvidenciaRepository(app)
        val vacia=repo.preparar(1)
        try {repo.finalizar(1,vacia,true);fail("No debe aceptar una foto vacía")}
        catch(e:IllegalStateException){assertTrue(e.message!!.contains("cámara"))}
        assertFalse(File(vacia).exists())
        val ajena=File(directorio,"ajena.pending").apply{writeText("preservar",Charsets.UTF_8)}
        try{repo.finalizar(1,ajena.absolutePath,false);fail("No debe tocar una ruta ajena")}
        catch(_:IllegalArgumentException){assertTrue(ajena.exists())}
        assertTrue(repo.listar(1).isEmpty())
    }


}
