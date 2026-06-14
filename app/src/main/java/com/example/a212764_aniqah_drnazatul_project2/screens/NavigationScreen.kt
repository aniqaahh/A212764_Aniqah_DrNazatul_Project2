package com.example.a212764_aniqah_drnazatul_project2.screens

import android.Manifest
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.a212764_aniqah_drnazatul_project2.calculateDistanceInKM
import com.example.a212764_aniqah_drnazatul_project2.data.AppDatabase
import com.example.a212764_aniqah_drnazatul_project2.data.WeatherLogEntity
import com.example.a212764_aniqah_drnazatul_project2.location.LocationHelper
import com.example.a212764_aniqah_drnazatul_project2.data.Trail
import com.example.a212764_aniqah_drnazatul_project2.network.WeatherRetrofitInstance
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun NavigationScreen(navController: NavController, trail: Trail?) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }

    Configuration.getInstance().userAgentValue = context.packageName
    if (trail == null) return

    var latitude by remember { mutableStateOf(2.9289) }
    var longitude by remember { mutableStateOf(101.7801) }
    var isSavingLog by remember { mutableStateOf(false) }

    val trailLat = trail.latitude?.toDoubleOrNull() ?: 2.9289
    val trailLon = trail.longitude?.toDoubleOrNull() ?: 101.7801
    val liveDistance = calculateDistanceInKM(latitude, longitude, trailLat, trailLon)
    val estimatedMinutesRemaining = (liveDistance * 12).toInt()

    val locationHelper = remember { LocationHelper(context) }
    val locationPermissionState = rememberPermissionState(permission = Manifest.permission.ACCESS_FINE_LOCATION)

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            locationHelper.getCurrentLocation(
                onLocationFetched = { lat, lon ->
                    latitude = lat
                    longitude = lon
                },
                onFailure = { }
            )
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        //
        if (locationPermissionState.status.isGranted) {
            AndroidView(
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(15.0)
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { mapView ->
                    val userPoint = GeoPoint(latitude, longitude)
                    val destinationPoint = GeoPoint(trailLat, trailLon)
                    mapView.controller.animateTo(userPoint)
                    mapView.overlays.clear()

                    val hikerMarker = Marker(mapView).apply {
                        position = userPoint
                        title = "Your Position"
                    }
                    val trailMarker = Marker(mapView).apply {
                        position = destinationPoint
                        title = trail.title
                    }
                    mapView.overlays.add(hikerMarker)
                    mapView.overlays.add(trailMarker)
                    mapView.invalidate()
                }
            )
        }

        // 🎯 FLOATING BUTTON RECENTER
        FloatingActionButton(
            onClick = {
                if (locationPermissionState.status.isGranted) {
                    locationHelper.getCurrentLocation(
                        onLocationFetched = { lat, lon ->
                            latitude = lat
                            longitude = lon
                        },
                        onFailure = { }
                    )
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 280.dp, end = 16.dp).size(48.dp)
        ) {
            Icon(Icons.Default.GpsFixed, contentDescription = null)
        }

        // 🗺️ PANEL DATA BINDING
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Text(trail.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text(trail.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NavStatItem(
                        label = "DISTANCE",
                        value = "${String.format(java.util.Locale.US, "%.1f", liveDistance)} KM",
                        icon = Icons.Default.Straighten
                    )

                    val remainingText = if (estimatedMinutesRemaining > 0) "$estimatedMinutesRemaining MIN" else "Arrived"
                    NavStatItem(
                        label = "REMAINING",
                        value = remainingText,
                        icon = Icons.Default.Timer
                    )

                    NavStatItem(
                        label = "ALTITUDE",
                        value = trail.elevation ?: "0m",
                        icon = Icons.Default.FilterHdr
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                // 🏁 SAVE TO ROOM DB ON FINISH
                Button(
                    onClick = {
                        isSavingLog = true
                        coroutineScope.launch {
                            try {
                                val weatherResponse = WeatherRetrofitInstance.api.getWeather(latitude, longitude)
                                val currentTemp = weatherResponse.current_weather.temperature

                                // 🛠️ FIX SEBIJI: Panggil terus getWeatherDescription asal dari fail WeatherScreen you!
                                val (weatherDesc, _) = com.example.a212764_aniqah_drnazatul_project2.screens.getWeatherDescription(weatherResponse.current_weather.weathercode)

                                val completedHikeLog = WeatherLogEntity(
                                    cityName = trail.title,
                                    temperature = currentTemp,
                                    condition = weatherDesc,
                                    latitude = latitude,
                                    longitude = longitude,
                                    timestamp = System.currentTimeMillis(),
                                    hikeDistance = liveDistance
                                )

                                database.weatherLogDao().insertLog(completedHikeLog)

                                isSavingLog = false
                                Toast.makeText(context, "🏁 Trail Log Saved to Fitness Dashboard!", Toast.LENGTH_LONG).show()
                                navController.popBackStack()
                            } catch (e: Exception) {
                                isSavingLog = false
                                Toast.makeText(context, "Error saving session: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2), contentColor = Color(0xFF991B1B)),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isSavingLog
                ) {
                    if (isSavingLog) {
                        CircularProgressIndicator(color = Color(0xFF991B1B), modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Finish & Log Hike Session", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- 📊 SUB-COMPONENT NAVSTATITEM ---
@Composable
fun NavStatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}