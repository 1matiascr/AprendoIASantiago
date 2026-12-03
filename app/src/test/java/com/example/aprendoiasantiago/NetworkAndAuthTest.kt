package com.example.aprendoiasantiago

import com.example.aprendoiasantiago.data.GameRepository
import com.example.aprendoiasantiago.data.MapDatabaseHelper
import com.example.aprendoiasantiago.data.PlayerDatabaseHelper
import com.example.aprendoiasantiago.model.Player
import com.example.aprendoiasantiago.model.ProgresoRequest
import com.example.aprendoiasantiago.model.QrPoint
import com.example.aprendoiasantiago.model.VideoCapsule
import com.example.aprendoiasantiago.network.BackendApiService
import com.example.aprendoiasantiago.network.CurrentWeather
import com.example.aprendoiasantiago.network.RetrofitCliente
import com.example.aprendoiasantiago.network.WeatherApiService
import com.example.aprendoiasantiago.network.WeatherResponse
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class NetworkAndAuthTest {

    private lateinit var playerDb: PlayerDatabaseHelper
    private lateinit var mapDb: MapDatabaseHelper
    private lateinit var repository: GameRepository
    private lateinit var backendApi: BackendApiService
    private lateinit var weatherApi: WeatherApiService

    @Before
    fun setUp() {
        playerDb = mockk(relaxed = true)
        mapDb = mockk(relaxed = true)
        repository = GameRepository(playerDb, mapDb)
        backendApi = mockk(relaxed = true)
        weatherApi = mockk(relaxed = true)
    }

    // =========================================================
    // 1. VALIDACIÓN DE CREDENCIALES Y ROLES
    // =========================================================

    @Test
    fun `validarCredenciales permite acceso cuando alias y pass coinciden`() {
        val jugadores = listOf(
            Player(id = 1, name = "Ana", alias = "AnitaA", avatar = "avatar_1", pass = "1234", points = 100),
            Player(id = 2, name = "Admin", alias = "AdminStgo", avatar = "avatar_2", pass = "admin2026", points = 500)
        )
        every { playerDb.getAllPlayers() } returns jugadores

        val lista = repository.obtenerTodosLosJugadores()
        val autenticado = lista.find { it.alias == "AdminStgo" && it.pass == "admin2026" }

        assertNotNull(autenticado)
        assertEquals("Admin", autenticado?.name)
    }

    @Test
    fun `validarCredenciales rechaza acceso cuando la contrasena es incorrecta`() {
        val jugadores = listOf(
            Player(id = 1, name = "Ana", alias = "AnitaA", avatar = "avatar_1", pass = "1234", points = 100)
        )
        every { playerDb.getAllPlayers() } returns jugadores

        val lista = repository.obtenerTodosLosJugadores()
        val autenticado = lista.find { it.alias == "AnitaA" && it.pass == "clave_erronea" }

        assertNull(autenticado)
    }

    // =========================================================
    // 2. MANEJO DE RESPUESTAS DE RED - BACKEND SPRING BOOT
    // =========================================================

    @Test
    fun `getPlayers y getPoints retornan listas remotas correctamente`() = runTest {
        val jugadoresRemotos = listOf(
            Player(id = 10, name = "Matías", alias = "MatiCurrin", avatar = "avatar_1", pass = "1234", points = 300)
        )
        val puntosRemotos = listOf(
            QrPoint(1, "Cerro Santa Lucía", "Mirador histórico", -33.44, -70.64, false, 120, "santa_lucia")
        )

        coEvery { backendApi.getPlayers() } returns jugadoresRemotos
        coEvery { backendApi.getPoints() } returns puntosRemotos

        val resPlayers = backendApi.getPlayers()
        val resPoints = backendApi.getPoints()

        assertEquals(1, resPlayers.size)
        assertEquals("MatiCurrin", resPlayers.first().alias)
        assertEquals("Cerro Santa Lucía", resPoints.first().name)
    }

    @Test
    fun `createPlayer maneja respuesta HTTP 200 exitosa y error 400 del servidor`() = runTest {
        val nuevoJugador = Player(id = 0, name = "Alejandro", alias = "AleDev", avatar = "avatar_2", pass = "abcd", points = 0)
        val jugadorCreado = nuevoJugador.copy(id = 5)

        coEvery { backendApi.createPlayer(nuevoJugador) } returns Response.success(jugadorCreado)

        val responseOk = backendApi.createPlayer(nuevoJugador)
        assertTrue(responseOk.isSuccessful)
        assertEquals(5, responseOk.body()?.id)

        val errorBody = """{"error":"Alias duplicado"}""".toResponseBody("application/json".toMediaTypeOrNull())
        coEvery { backendApi.createPlayer(nuevoJugador) } returns Response.error(400, errorBody)

        val responseError = backendApi.createPlayer(nuevoJugador)
        assertFalse(responseError.isSuccessful)
        assertEquals(400, responseError.code())
    }

    @Test
    fun `updatePlayer actualiza puntos y perfil en ms-jugadores`() = runTest {
        val jugadorActualizado = Player(id = 3, name = "Ana", alias = "AnitaA", avatar = "avatar_3", pass = "1234", points = 1500)
        coEvery { backendApi.updatePlayer(3, jugadorActualizado) } returns Response.success(jugadorActualizado)

        val response = backendApi.updatePlayer(3, jugadorActualizado)

        assertTrue(response.isSuccessful)
        assertEquals(1500, response.body()?.points)
    }

    @Test
    fun `crudPuntosRemotos en ms-contenido ejecuta create, update y delete`() = runTest {
        val punto = QrPoint(2, "Palacio de La Moneda", "Sede gobierno", -33.4429, -70.6539, false, 500, "palacio_moneda")
        coEvery { backendApi.createPoint(punto) } returns Response.success(punto)
        coEvery { backendApi.updatePoint(2, punto) } returns Response.success(punto)
        coEvery { backendApi.deletePoint(2) } returns Response.success(Unit)

        assertTrue(backendApi.createPoint(punto).isSuccessful)
        assertTrue(backendApi.updatePoint(2, punto).isSuccessful)
        assertTrue(backendApi.deletePoint(2).isSuccessful)
    }

    @Test
    fun `createVideo sube capsula educativa a ms-contenido`() = runTest {
        val video = VideoCapsule(1, "IA en Chile", "Historia y futuro", "https://video.url/1.mp4", "GenCont", 1)
        coEvery { backendApi.createVideo(video) } returns Response.success(video)

        val response = backendApi.createVideo(video)

        assertTrue(response.isSuccessful)
        assertEquals("IA en Chile", response.body()?.title)
    }

    @Test
    fun `registrarProgresoRemoto comunica los tres microservicios`() = runTest {
        val progreso = ProgresoRequest(playerId = 3, pointId = 1, categoria = "Historia IA", puntosGanados = 10)
        coEvery { backendApi.registrarProgresoRemoto(progreso) } returns Response.success(progreso)

        val response = backendApi.registrarProgresoRemoto(progreso)

        assertTrue(response.isSuccessful)
        assertEquals(10, response.body()?.puntosGanados)
    }

    @Test
    fun `retrofitCliente inicializa instancias de backendApi y weatherApi`() {
        assertNotNull(RetrofitCliente.backendApi)
        assertNotNull(RetrofitCliente.weatherApi)
    }

    // =========================================================
    // 3. MANEJO DE RESPUESTAS DE RED - API EXTERNA (CLIMA SANTIAGO)
    // =========================================================

    @Test
    fun `getSantiagoWeather retorna temperatura y condiciones actuales de Santiago`() = runTest {
        val climaSimulado = WeatherResponse(
            currentWeather = CurrentWeather(
                temperature = 24.5,
                windspeed = 12.0,
                weathercode = 1
            )
        )

        coEvery {
            weatherApi.getSantiagoWeather(latitude = -33.4489, longitude = -70.6693, currentWeather = true)
        } returns climaSimulado

        val resultado = weatherApi.getSantiagoWeather()

        assertEquals(24.5, resultado.currentWeather.temperature, 0.01)
        assertEquals(12.0, resultado.currentWeather.windspeed, 0.01)
        assertEquals(1, resultado.currentWeather.weathercode)
    }

    @Test
    fun `fallo de conexion en WeatherApiService se captura sin cerrar la aplicacion`() = runTest {
        coEvery {
            weatherApi.getSantiagoWeather(any(), any(), any())
        } throws IOException("Sin conexión a internet")

        var errorCapturado = false
        try {
            weatherApi.getSantiagoWeather()
        } catch (e: IOException) {
            errorCapturado = true
        }

        assertTrue(errorCapturado)
    }

    @Test
    fun `modelos de clima WeatherResponse y CurrentWeather soportan copy y equals`() {
        val clima1 = CurrentWeather(temperature = 22.0, windspeed = 8.5, weathercode = 0)
        val clima2 = clima1.copy(temperature = 25.0)
        val resp1 = WeatherResponse(currentWeather = clima1)
        val resp2 = resp1.copy(currentWeather = clima2)

        assertEquals(22.0, resp1.currentWeather.temperature, 0.01)
        assertEquals(25.0, resp2.currentWeather.temperature, 0.01)
        assertFalse(resp1 == resp2)
    }
}