package com.example.aprendoiasantiago.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.aprendoiasantiago.network.RetrofitCliente

@Composable
fun ClimaSantiagoCard() {
    var temperature by remember { mutableStateOf<Double?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            val response = RetrofitCliente.weatherApi.getSantiagoWeather()
            temperature = response.currentWeather.temperature
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Sin conexión al servicio de clima"
        } finally {
            isLoading = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (errorMessage != null)
                MaterialTheme.colorScheme.errorContainer
            else
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Consultando clima de Santiago...")
                }
                errorMessage != null -> {
                    Text(
                        text = "⚠️ Servicio de Clima caído: $errorMessage",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                temperature != null -> {
                    Text(
                        text = "🌤️ Clima en Santiago: $temperature °C (API Externa)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}