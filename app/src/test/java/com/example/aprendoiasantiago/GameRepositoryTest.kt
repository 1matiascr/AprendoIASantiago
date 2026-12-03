package com.example.aprendoiasantiago

import android.util.Log
import com.example.aprendoiasantiago.data.GameRepository
import com.example.aprendoiasantiago.data.MapDatabaseHelper
import com.example.aprendoiasantiago.data.PlayerDatabaseHelper
import com.example.aprendoiasantiago.model.Player
import com.example.aprendoiasantiago.model.ProgresoRequest
import com.example.aprendoiasantiago.model.QrPoint
import com.example.aprendoiasantiago.model.VideoCapsule
import com.example.aprendoiasantiago.network.BackendApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class GameRepositoryTest {

    private lateinit var playerDb: PlayerDatabaseHelper
    private lateinit var mapDb: MapDatabaseHelper
    private lateinit var backendApi: BackendApiService
    private lateinit var repository: GameRepository

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.e(any(), any()) } returns 0

        playerDb = mockk(relaxed = true)
        mapDb = mockk(relaxed = true)
        backendApi = mockk(relaxed = true)
        repository = GameRepository(playerDb, mapDb, backendApi)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    // ==========================================
    // 1. PRUEBAS LOCALES ORIGINALES (13 TESTS)
    // ==========================================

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
        val progresoMock = ProgresoRequest(playerId = 1, pointId = 3, categoria = "Historia IA", puntosGanados = 10)
        every { playerDb.getPlayerById(1) } returns playerMock
        coEvery { backendApi.registrarProgresoRemoto(any()) } returns Response.success(progresoMock)

        val resultado = repository.registrarEscaneoQr(playerId = 1, pointId = 3)

        assertEquals(playerMock, resultado)
        verify(exactly = 1) { mapDb.markPointAsCompleted(3) }
        verify(exactly = 1) { playerDb.addPointsToPlayer(1, 10) }
        coVerify(timeout = 1000, exactly = 1) {
            backendApi.registrarProgresoRemoto(progresoMock)
        }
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

    // ==========================================
    // 2. PRUEBAS DE SINCRONIZACIÓN MICROSERVICIOS
    // ==========================================

    @Test
    fun registrarJugador_exitoso_guardaEnBackendYSQLite() = runTest {
        val nuevo = Player(10, "Carlos", "Carlitos", "avatar_1", 0, 0, "1234")
        coEvery { backendApi.createPlayer(nuevo) } returns Response.success(nuevo)

        val resultado = repository.registrarJugador(nuevo)

        assertEquals(nuevo, resultado)
        verify(exactly = 1) { playerDb.insertPlayer("Carlos", "Carlitos", "1234", "avatar_1") }
    }

    @Test(expected = Exception::class)
    fun registrarJugador_errorHttp_lanzaExcepcion() = runTest {
        val nuevo = Player(10, "Carlos", "Carlitos", "avatar_1", 0, 0, "1234")
        coEvery { backendApi.createPlayer(nuevo) } returns Response.error(500, "Error".toResponseBody())

        repository.registrarJugador(nuevo)
    }

    @Test
    fun sincronizarJugadorRemoto_exitoso_llamaUpdatePlayer() = runTest {
        val player = Player(3, "Ana", "AnitaA", "avatar_3", 1300, 13, "1234")
        coEvery { backendApi.updatePlayer(3, player) } returns Response.success(player)

        repository.sincronizarJugadorRemoto(player)

        coVerify(exactly = 1) { backendApi.updatePlayer(3, player) }
    }

    @Test(expected = Exception::class)
    fun sincronizarJugadorRemoto_errorHttp_lanzaExcepcion() = runTest {
        val player = Player(3, "Ana", "AnitaA", "avatar_3", 1300, 13, "1234")
        coEvery { backendApi.updatePlayer(3, player) } returns Response.error(404, "Not Found".toResponseBody())

        repository.sincronizarJugadorRemoto(player)
    }

    @Test
    fun crearLocacionSincronizada_exitoso_guardaRemotoYLocal() = runTest {
        val punto = QrPoint(1, "Plaza", "Desc", -33.4, -70.6, false, 100, "img")
        coEvery { backendApi.createPoint(punto) } returns Response.success(punto)
        every { mapDb.insertPoint(punto) } returns true

        val resultado = repository.crearLocacionSincronizada(punto)

        assertTrue(resultado)
        verify(exactly = 1) { mapDb.insertPoint(punto) }
    }

    @Test(expected = Exception::class)
    fun crearLocacionSincronizada_errorHttp_lanzaExcepcion() = runTest {
        val punto = QrPoint(1, "Plaza", "Desc", -33.4, -70.6, false, 100, "img")
        coEvery { backendApi.createPoint(punto) } returns Response.error(400, "Bad Request".toResponseBody())

        repository.crearLocacionSincronizada(punto)
    }

    @Test
    fun actualizarLocacionSincronizada_exitoso_actualizaRemotoYLocal() = runTest {
        val punto = QrPoint(1, "Plaza Editada", "Desc", -33.4, -70.6, false, 100, "img")
        coEvery { backendApi.updatePoint(1, punto) } returns Response.success(punto)
        every { mapDb.updatePoint(punto) } returns true

        val resultado = repository.actualizarLocacionSincronizada(punto)

        assertTrue(resultado)
        verify(exactly = 1) { mapDb.updatePoint(punto) }
    }

    @Test(expected = Exception::class)
    fun actualizarLocacionSincronizada_errorHttp_lanzaExcepcion() = runTest {
        val punto = QrPoint(1, "Plaza Editada", "Desc", -33.4, -70.6, false, 100, "img")
        coEvery { backendApi.updatePoint(1, punto) } returns Response.error(500, "Error".toResponseBody())

        repository.actualizarLocacionSincronizada(punto)
    }

    @Test
    fun eliminarLocacionSincronizada_exitoso_eliminaRemotoYLocal() = runTest {
        coEvery { backendApi.deletePoint(2) } returns Response.success(Unit)
        every { mapDb.deletePoint(2) } returns true

        val resultado = repository.eliminarLocacionSincronizada(2)

        assertTrue(resultado)
        verify(exactly = 1) { mapDb.deletePoint(2) }
    }

    @Test(expected = Exception::class)
    fun eliminarLocacionSincronizada_errorHttp_lanzaExcepcion() = runTest {
        coEvery { backendApi.deletePoint(2) } returns Response.error(404, "Not Found".toResponseBody())

        repository.eliminarLocacionSincronizada(2)
    }

    @Test
    fun subirVideoSincronizado_exitoso_retornaVideoGuardado() = runTest {
        val video = mockk<VideoCapsule>(relaxed = true)
        coEvery { backendApi.createVideo(video) } returns Response.success(video)

        val resultado = repository.subirVideoSincronizado(video)

        assertEquals(video, resultado)
        coVerify(exactly = 1) { backendApi.createVideo(video) }
    }

    @Test(expected = Exception::class)
    fun subirVideoSincronizado_errorHttp_lanzaExcepcion() = runTest {
        val video = mockk<VideoCapsule>(relaxed = true)
        coEvery { backendApi.createVideo(video) } returns Response.error(500, "Error".toResponseBody())

        repository.subirVideoSincronizado(video)
    }

    @Test
    fun progresoRequest_valoresPorDefectoYPropiedades_sonCorrectos() {
        val reqDefault = ProgresoRequest(playerId = 1, pointId = 2)
        assertEquals(1, reqDefault.playerId)
        assertEquals(2, reqDefault.pointId)
        assertEquals("Historia IA", reqDefault.categoria)
        assertEquals(10, reqDefault.puntosGanados)
    }

    @Test
    fun videoCapsule_valoresPorDefectoYPropiedades_sonCorrectos() {
        val capsule = VideoCapsule(
            title = "Introducción a Redes Neuronales",
            description = "Cápsula educativa sobre IA",
            videoUrl = "https://example.com/video.mp4",
            creatorName = "GenCont",
            pointId = 1
        )

        assertEquals(0, capsule.id)
        assertEquals("Introducción a Redes Neuronales", capsule.title)
        assertEquals("Cápsula educativa sobre IA", capsule.description)
        assertEquals("https://example.com/video.mp4", capsule.videoUrl)
        assertEquals("GenCont", capsule.creatorName)
        assertEquals(1, capsule.pointId)
    }

    @Test
    fun videoCapsule_copyYEquals_funcionanCorrectamente() {
        val original = VideoCapsule(1, "Título 1", "Desc", "url1", "Admin", 2)
        val copia = original.copy(title = "Título 2")

        assertEquals(1, copia.id)
        assertEquals("Título 2", copia.title)
        assertEquals(original.videoUrl, copia.videoUrl)
    }
}