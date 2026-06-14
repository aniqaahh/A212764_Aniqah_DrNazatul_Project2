package com.example.a212764_aniqah_drnazatul_project2.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a212764_aniqah_drnazatul_project2.network.WeatherRetrofitInstance
import kotlinx.coroutines.launch

@Composable
fun WeatherScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // States untuk simpan data internet
    var temperature by remember { mutableStateOf<Double?>(null) }
    var weatherCode by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Koordinat Target (Bangi / UKM)
    val bangiLat = 2.9289
    val bangiLon = 101.7801

    // Fungsi untuk panggil API internet Open-Meteo
    fun fetchLiveWeatherData() {
        isLoading = true
        coroutineScope.launch {
            try {
                val response = WeatherRetrofitInstance.api.getWeather(bangiLat, bangiLon)
                temperature = response.current_weather.temperature
                weatherCode = response.current_weather.weathercode
                isLoading = false
            } catch (e: Exception) {
                isLoading = false
                Toast.makeText(context, "Network Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Auto fetch sekali bila screen dibuka
    LaunchedEffect(Unit) {
        fetchLiveWeatherData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Cloud,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Bangi Trail Weather Status",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Live Eco-Safety Telemetry Monitoring",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (isLoading) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        } else if (temperature != null && weatherCode != null) {
            val (desc, emoji) = com.example.a212764_aniqah_drnazatul_project2.screens.getWeatherDescription(weatherCode!!)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = emoji,
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$temperature°C",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = desc,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { fetchLiveWeatherData() },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refresh Live Weather", fontWeight = FontWeight.Bold)
        }
    }
}


fun getWeatherDescription(code: Int): Pair<String, String> {
    return when (code) {
        0 -> Pair("Clear Sky", "☀️")
        1, 2, 3 -> Pair("Partly Cloudy", "⛅")
        45, 48 -> Pair("Foggy", "🌫️")
        51, 53, 55 -> Pair("Drizzle", "🌧️")
        61, 63, 65 -> Pair("Rainy ❌ Avoid Hiking!", "🌧️")
        80, 81, 82 -> Pair("Rain Showers", "🌦️")
        95, 96, 99 -> Pair("Thunderstorm ❌ Danger!", "⛈️")
        else -> Pair("Stable Weather", "🍃")
    }
}