package com.example.aprendoiasantiago

import com.example.aprendoiasantiago.data.GameRepository
import com.example.aprendoiasantiago.data.MapDatabaseHelper
import com.example.aprendoiasantiago.data.PlayerDatabaseHelper
import com.example.aprendoiasantiago.model.Player
import com.example.aprendoiasantiago.model.QrPoint
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GameRepositoryTest {

    private lateinit var playerDb: PlayerDatabaseHelper
    private lateinit var mapDb: MapDatabaseHelper
    private lateinit var repository: GameRepository

    @Before
    fun setUp() {
        playerDb = mockk(relaxed = true)
        mapDb = mockk(relaxed = true)
        repository = GameRepository(playerDb, mapDb)
    }

    @Test
    fun obtenerTodosLosJugadores_retornaListaDesdePlayerDb() {
        val jugadores = listOf(mockk<Player>(), mockk<Player>())
        every { playerDb.getAllPlayers() } returns jugadores

        val resultado = repository.obtenerTodosLosJugadores()

        assertEquals(2, resultado.size)
        verify(exactly = 1) { playerDb.getAllPlayers() }
    }

    @Test
    fun obtenerJugadorPorId_retornaJugadorCorrespondiente() {
        val playerMock = mockk<Player>()
        every { playerDb.getPlayerById(1) } returns playerMock

        val resultado = repository.obtenerJugadorPorId(1)

        assertEquals(playerMock, resultado)
        verify(exactly = 1) { playerDb.getPlayerById(1) }
    }

    @Test
    fun sumarPuntosJugador_conPuntosPositivos_sumaYRetornaJugador() {
        val playerMock = mockk<Player>()
        every { playerDb.getPlayerById(1) } returns playerMock

        val resultado = repository.sumarPuntosJugador(1, 20)

        assertEquals(playerMock, resultado)
        verify(exactly = 1) { playerDb.addPointsToPlayer(1, 20) }
        verify(exactly = 1) { playerDb.getPlayerById(1) }
    }

    @Test
    fun sumarPuntosJugador_conPuntosCeroONegativos_noSumaPuntos() {
        val playerMock = mockk<Player>()
        every { playerDb.getPlayerById(1) } returns playerMock

        val resultado = repository.sumarPuntosJugador(1, 0)

        assertEquals(playerMock, resultado)
        verify(exactly = 0) { playerDb.addPointsToPlayer(any(), any()) }
        verify(exactly = 1) { playerDb.getPlayerById(1) }
    }

    @Test
    fun obtenerTodasLasLocaciones_retornaTodasLasLocaciones() {
        val puntos = listOf(mockk<QrPoint>(), mockk<QrPoint>())
        every { mapDb.getAllPoints() } returns puntos

        val resultado = repository.obtenerTodasLasLocaciones()

        assertEquals(2, resultado.size)
        verify(exactly = 1) { mapDb.getAllPoints() }
    }

    @Test
    fun obtenerLocacionesCompletadas_filtraSoloCompletadas() {
        val completada = mockk<QrPoint> { every { isCompleted } returns true }
        val pendiente = mockk<QrPoint> { every { isCompleted } returns false }
        every { mapDb.getAllPoints() } returns listOf(completada, pendiente)

        val resultado = repository.obtenerLocacionesCompletadas()

        assertEquals(1, resultado.size)
        assertEquals(completada, resultado.first())
    }

    @Test
    fun obtenerLocacionesPendientes_filtraSoloNoCompletadas() {
        val completada = mockk<QrPoint> { every { isCompleted } returns true }
        val pendiente = mockk<QrPoint> { every { isCompleted } returns false }
        every { mapDb.getAllPoints() } returns listOf(completada, pendiente)

        val resultado = repository.obtenerLocacionesPendientes()

        assertEquals(1, resultado.size)
        assertEquals(pendiente, resultado.first())
    }

    @Test
    fun crearLocacion_insertaPuntoEnMapDb() {
        val punto = mockk<QrPoint>()
        every { mapDb.insertPoint(punto) } returns true

        val resultado = repository.crearLocacion(punto)

        assertTrue(resultado)
        verify(exactly = 1) { mapDb.insertPoint(punto) }
    }

    @Test
    fun actualizarLocacion_actualizaPuntoEnMapDb() {
        val punto = mockk<QrPoint>()
        every { mapDb.updatePoint(punto) } returns true

        val resultado = repository.actualizarLocacion(punto)

        assertTrue(resultado)
        verify(exactly = 1) { mapDb.updatePoint(punto) }
    }

    @Test
    fun eliminarLocacion_eliminaPuntoPorIdEnMapDb() {
        every { mapDb.deletePoint(5) } returns true

        val resultado = repository.eliminarLocacion(5)

        assertTrue(resultado)
        verify(exactly = 1) { mapDb.deletePoint(5) }
    }

    @Test
    fun registrarEscaneoQr_marcaCompletadaYSumaPuntosBase() {
        val playerMock = mockk<Player>()
        every { playerDb.getPlayerById(1) } returns playerMock

        val resultado = repository.registrarEscaneoQr(playerId = 1, pointId = 3)

        assertEquals(playerMock, resultado)
        verify(exactly = 1) { mapDb.markPointAsCompleted(3) }
        verify(exactly = 1) { playerDb.addPointsToPlayer(1, 10) }
    }

    @Test
    fun registrarVideoCompletado_sumaPuntosBonusAlJugador() {
        val playerMock = mockk<Player>()
        every { playerDb.getPlayerById(1) } returns playerMock

        val resultado = repository.registrarVideoCompletado(playerId = 1, puntosBonus = 50)

        assertEquals(playerMock, resultado)
        verify(exactly = 1) { playerDb.addPointsToPlayer(1, 50) }
    }

    @Test
    fun registrarSelfieTuristica_suma100PuntosPorDefecto() {
        val playerMock = mockk<Player>()
        every { playerDb.getPlayerById(1) } returns playerMock

        val resultado = repository.registrarSelfieTuristica(playerId = 1)

        assertEquals(playerMock, resultado)
        verify(exactly = 1) { playerDb.addPointsToPlayer(1, 100) }
    }
}