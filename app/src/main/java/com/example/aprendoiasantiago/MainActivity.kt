package com.example.aprendoiasantiago

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.aprendoiasantiago.model.Player
import com.example.aprendoiasantiago.model.QrPoint
import com.example.aprendoiasantiago.network.RetrofitCliente
import com.example.aprendoiasantiago.ui.screens.*
import com.example.aprendoiasantiago.ui.theme.AprendoIASantiagoTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AprendoIASantiagoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BackendConnectionGate {
                        AppNavigation()
                    }
                }
            }
        }
    }
}

@Composable
fun BackendConnectionGate(content: @Composable () -> Unit) {
    var estadoConexion by remember { mutableStateOf("CARGANDO") } // "CARGANDO", "CONECTADO", "ERROR"
    var detalleError by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun verificarServidor() {
        estadoConexion = "CARGANDO"
        scope.launch {
            try {
                // Si el Gateway o alguno de los 2 microservicios está caído, Retrofit lanzará una excepción aquí
                RetrofitCliente.backendApi.getPlayers()
                RetrofitCliente.backendApi.getPoints()
                estadoConexion = "CONECTADO"
            } catch (e: retrofit2.HttpException) {
                detalleError = "Uno de los microservicios respondió con error HTTP ${e.code()}.\nVerifica que api-gateway, ms-jugadores y ms-contenido estén activos."
                estadoConexion = "ERROR"
            } catch (e: Exception) {
                detalleError = "No se pudo conectar al servidor Backend (puerto 8080).\nEnciende los microservicios en Spring Boot e intenta nuevamente."
                estadoConexion = "ERROR"
            }
        }
    }

    LaunchedEffect(Unit) {
        verificarServidor()
    }

    when (estadoConexion) {
        "CARGANDO" -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Conectando con los microservicios...")
                }
            }
        }

        "ERROR" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Backend Desconectado",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = detalleError,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { verificarServidor() }) {
                        Text("Reintentar conexión")
                    }
                }
            }
        }

        "CONECTADO" -> {
            content()
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf("welcome") }
    var selectedPlayer by remember { mutableStateOf<Player?>(null) }
    var selectedPoint by remember { mutableStateOf<QrPoint?>(null) }

    // Variables para capturar coordenadas al presionar sostenido en el mapa (Admin)
    var initialLat by remember { mutableStateOf<Double?>(null) }
    var initialLng by remember { mutableStateOf<Double?>(null) }

    // Control del botón físico o gesto de volver atrás en Android
    BackHandler(enabled = currentScreen != "welcome") {
        when (currentScreen) {
            "registro" -> currentScreen = "player_selection"
            "player_selection" -> currentScreen = "welcome"
            "dashboard" -> currentScreen = "player_selection"
            "editar_perfil" -> currentScreen = "dashboard"
            "gestionar_locaciones" -> currentScreen = "dashboard"
            "subir_video" -> currentScreen = "dashboard"
            "coleccion" -> currentScreen = "dashboard"
            "mapa" -> currentScreen = "dashboard"
            "detalle_punto" -> currentScreen = "mapa"
            else -> currentScreen = "welcome"
        }
    }

    when (currentScreen) {
        "welcome" -> {
            WelcomeScreen(
                onComenzarClick = { currentScreen = "player_selection" }
            )
        }

        "registro" -> {
            RegistroJugadorScreen(
                onNavigateBack = { currentScreen = "player_selection" },
                onRegistroExitoso = { currentScreen = "player_selection" }
            )
        }

        "player_selection" -> {
            PlayerSelectionScreen(
                onPlayerSelected = { player: Player ->
                    selectedPlayer = player
                    currentScreen = "dashboard"
                },
                onNavigateToRegister = { currentScreen = "registro" }
            )
        }

        "dashboard" -> {
            DashboardScreen(
                player = selectedPlayer,
                onNavigateToMapa = { currentScreen = "mapa" },
                onNavigateToEscaner = { currentScreen = "detalle_punto" },
                onNavigateToColeccion = { currentScreen = "coleccion" },
                onNavigateToPerfil = { currentScreen = "player_selection" },
                onNavigateToEditarPerfil = { currentScreen = "editar_perfil" },
                onNavigateToGestionLocaciones = {
                    initialLat = null
                    initialLng = null
                    currentScreen = "gestionar_locaciones"
                },
                onNavigateToSubirVideo = { currentScreen = "subir_video" },
                onNavigateBack = { currentScreen = "player_selection" }
            )
        }

        "gestionar_locaciones" -> {
            GestionLocacionesScreen(
                initialLat = initialLat,
                initialLng = initialLng,
                onNavigateBack = { currentScreen = "dashboard" }
            )
        }

        "subir_video" -> {
            SubirVideoScreen(
                onNavigateBack = { currentScreen = "dashboard" }
            )
        }

        "editar_perfil" -> {
            EditarPerfilScreen(
                player = selectedPlayer,
                onNavigateBack = { currentScreen = "dashboard" },
                onPerfilActualizado = { currentScreen = "dashboard" }
            )
        }

        "coleccion" -> {
            ColeccionScreen(
                activePlayer = selectedPlayer,
                onPlayerUpdated = { updatedPlayer ->
                    selectedPlayer = updatedPlayer
                },
                onNavigateBack = { currentScreen = "dashboard" }
            )
        }

        "mapa" -> {
            MapScreen(
                activePlayer = selectedPlayer,
                onNavigateToPointDetail = { point ->
                    selectedPoint = point
                    currentScreen = "detalle_punto"
                },
                onNavigateToGestionLocaciones = {
                    initialLat = null
                    initialLng = null
                    currentScreen = "gestionar_locaciones"
                },
                onNavigateToCrearPuntoEnCoords = { lat, lng ->
                    initialLat = lat
                    initialLng = lng
                    currentScreen = "gestionar_locaciones"
                },
                onNavigateBack = { currentScreen = "dashboard" }
            )
        }

        "detalle_punto" -> {
            DetallePuntoScreen(
                point = selectedPoint,
                activePlayer = selectedPlayer,
                onNavigateBack = { currentScreen = "mapa" },
                onPointCompleted = { updatedPlayer ->
                    selectedPlayer = updatedPlayer
                    currentScreen = "dashboard"
                }
            )
        }
    }
}