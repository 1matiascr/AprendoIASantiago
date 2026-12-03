package com.example.aprendoiasantiago.data

import android.util.Log
import com.example.aprendoiasantiago.model.Player
import com.example.aprendoiasantiago.model.ProgresoRequest
import com.example.aprendoiasantiago.model.QrPoint
import com.example.aprendoiasantiago.model.VideoCapsule
import com.example.aprendoiasantiago.network.BackendApiService
import com.example.aprendoiasantiago.network.RetrofitCliente
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GameRepository(
    private val playerDb: PlayerDatabaseHelper,
    private val mapDb: MapDatabaseHelper,
    private val backendApi: BackendApiService = RetrofitCliente.backendApi
) {

    // ==========================================
    // 1. GESTIÓN DE JUGADORES Y PUNTOS
    // ==========================================

    fun obtenerTodosLosJugadores(): List<Player> {
        return playerDb.getAllPlayers()
    }

    fun obtenerJugadorPorId(playerId: Int): Player? {
        return playerDb.getPlayerById(playerId)
    }

    /**
     * Exige respuesta exitosa del microservicio ms-jugadores (POST /api/players) antes de guardar en SQLite.
     */
    suspend fun registrarJugador(player: Player): Player {
        val response = backendApi.createPlayer(player)
        if (!response.isSuccessful || response.body() == null) {
            throw Exception("Error del servidor al crear jugador: HTTP ${response.code()}")
        }

        val creadoRemoto = response.body()!!
        Log.d("BACKEND_SYNC", "Jugador guardado en Spring Boot: $creadoRemoto")

        playerDb.insertPlayer(
            name = creadoRemoto.name,
            alias = creadoRemoto.alias,
            pass = creadoRemoto.pass,
            avatar = creadoRemoto.avatar
        )
        return creadoRemoto
    }

    /**
     * Sincroniza la actualización de puntos/perfil con ms-jugadores (PUT /api/players/{id}).
     */
    suspend fun sincronizarJugadorRemoto(player: Player) {
        val response = backendApi.updatePlayer(player.id, player)
        if (!response.isSuccessful) {
            throw Exception("Error HTTP al actualizar jugador: ${response.code()}")
        }
        Log.d("BACKEND_SYNC", "Jugador actualizado en Spring Boot: ${player.id}")
    }

    fun sumarPuntosJugador(playerId: Int, puntos: Int): Player? {
        if (puntos <= 0) return playerDb.getPlayerById(playerId)
        playerDb.addPointsToPlayer(playerId, puntos)
        return playerDb.getPlayerById(playerId)
    }

    // ==========================================
    // 2. GESTIÓN DE LOCACIONES QR (MS-CONTENIDO + LOCAL)
    // ==========================================

    fun obtenerTodasLasLocaciones(): List<QrPoint> {
        return mapDb.getAllPoints()
    }

    fun obtenerLocacionesCompletadas(): List<QrPoint> {
        return mapDb.getAllPoints().filter { it.isCompleted }
    }

    fun obtenerLocacionesPendientes(): List<QrPoint> {
        return mapDb.getAllPoints().filter { !it.isCompleted }
    }

    fun crearLocacion(point: QrPoint): Boolean {
        return mapDb.insertPoint(point)
    }

    /**
     * Guarda el punto QR primero en ms-contenido (POST /api/points) y luego en SQLite.
     */
    suspend fun crearLocacionSincronizada(point: QrPoint): Boolean {
        val response = backendApi.createPoint(point)
        if (!response.isSuccessful || response.body() == null) {
            throw Exception("Error del servidor al crear punto QR: HTTP ${response.code()}")
        }

        val creadoRemoto = response.body()!!
        Log.d("BACKEND_SYNC", "Punto QR guardado en ms-contenido: $creadoRemoto")
        return mapDb.insertPoint(creadoRemoto)
    }

    fun actualizarLocacion(point: QrPoint): Boolean {
        return mapDb.updatePoint(point)
    }

    /**
     * Actualiza el punto QR primero en ms-contenido (PUT /api/points/{id}) y luego en SQLite.
     */
    suspend fun actualizarLocacionSincronizada(point: QrPoint): Boolean {
        val response = backendApi.updatePoint(point.id, point)
        if (!response.isSuccessful || response.body() == null) {
            throw Exception("Error del servidor al actualizar punto QR: HTTP ${response.code()}")
        }

        val actualizadoRemoto = response.body()!!
        Log.d("BACKEND_SYNC", "Punto QR actualizado en ms-contenido: ${actualizadoRemoto.id}")
        return mapDb.updatePoint(actualizadoRemoto)
    }

    fun eliminarLocacion(pointId: Int): Boolean {
        return mapDb.deletePoint(pointId)
    }

    /**
     * Elimina el punto QR primero en ms-contenido (DELETE /api/points/{id}) y luego en SQLite.
     */
    suspend fun eliminarLocacionSincronizada(pointId: Int): Boolean {
        val response = backendApi.deletePoint(pointId)
        if (!response.isSuccessful) {
            throw Exception("Error del servidor al eliminar punto QR: HTTP ${response.code()}")
        }

        Log.d("BACKEND_SYNC", "Punto QR eliminado en ms-contenido: $pointId")
        return mapDb.deletePoint(pointId)
    }

    // ==========================================
    // 3. GESTIÓN DE CÁPSULAS DE VIDEO (MS-CONTENIDO)
    // ==========================================

    /**
     * Envía una nueva cápsula de video creada por el rol Creador hacia ms-contenido (POST /api/videos).
     */
    suspend fun subirVideoSincronizado(video: VideoCapsule): VideoCapsule {
        val response = backendApi.createVideo(video)
        if (!response.isSuccessful || response.body() == null) {
            throw Exception("Error del servidor al subir video: HTTP ${response.code()}")
        }

        val guardadoRemoto = response.body()!!
        Log.d("BACKEND_SYNC", "Video guardado en ms-contenido: $guardadoRemoto")
        return guardadoRemoto
    }

    // ==========================================
    // 4. FLUJOS DE EXPLORACIÓN Y RECOMPENSAS
    // ==========================================

    fun registrarEscaneoQr(playerId: Int, pointId: Int, puntosBase: Int = 10): Player? {
        mapDb.markPointAsCompleted(pointId)
        val jugadorLocal = sumarPuntosJugador(playerId, puntosBase)

        // Comunica los 3 microservicios: ms-progreso valida el jugador (ms-jugadores) y el punto (ms-contenido)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val request = ProgresoRequest(
                    playerId = playerId,
                    pointId = pointId,
                    categoria = "Historia IA",
                    puntosGanados = puntosBase
                )
                val response = backendApi.registrarProgresoRemoto(request)
                if (response.isSuccessful) {
                    Log.d("BACKEND_SYNC", "Progreso registrado entre los 3 MS: ${response.body()}")
                } else {
                    Log.w("BACKEND_SYNC", "No se pudo sincronizar progreso remoto: HTTP ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("BACKEND_SYNC", "Error de red sincronizando ms-progreso: ${e.message}")
            }
        }

        return jugadorLocal
    }

    fun registrarVideoCompletado(playerId: Int, puntosBonus: Int): Player? {
        return sumarPuntosJugador(playerId, puntosBonus)
    }

    fun registrarSelfieTuristica(playerId: Int, puntosSelfie: Int = 100): Player? {
        return sumarPuntosJugador(playerId, puntosSelfie)
    }

}