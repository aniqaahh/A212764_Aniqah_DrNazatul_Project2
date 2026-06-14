package com.example.a212764_aniqah_drnazatul_project2.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a212764_aniqah_drnazatul_project2.data.AppDatabase
import com.example.a212764_aniqah_drnazatul_project2.data.WeatherLogEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ActivityScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // 1. Bina / Ambil instance database di baris paling atas sekali
    val database = remember { AppDatabase.getDatabase(context) }

    // 2. Stream data secara Live dari pipeline Room Database
    val weatherLogs by database.weatherLogDao().getAllLogs().collectAsState(initial = emptyList())

    // 3. Jalankan pengiraan matematik dinamik yang bersih (Bebas Duplikasi!)
    val totalHikes = weatherLogs.size
    val totalDistanceKm = weatherLogs.sumOf { it.hikeDistance } // Mengira jumlah KM terkumpul dari GPS
    val safeHikesCount = weatherLogs.count { !it.condition.contains("rain", ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp)
            .padding(bottom = 56.dp) // Clearance supaya tidak tersorok di belakang BottomNav
    ) {
        // --- REAL APP FITNESS HEADER ---
        Text(
            text = "My Fitness Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Track your trail progression and localized log history",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // --- 🏃‍♂️ THE STATS QUICK DASHBOARD ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardCard(
                title = "Total Trails",
                value = "$totalHikes done",
                icon = Icons.Default.DirectionsWalk,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.weight(1f)
            )
            DashboardCard(
                title = "Est. Distance",
                value = String.format(Locale.US, "%.1f KM", totalDistanceKm),
                icon = Icons.Default.Explore,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.weight(1f)
            )
            DashboardCard(
                title = "Safe Windows",
                value = "$safeHikesCount verified",
                icon = Icons.Default.Favorite,
                containerColor = Color(0xFFE2F1E8),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- LIST SECTION TITLE ---
        Text(
            text = "Recent Trail Logs History",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))

        // --- DYNAMIC LOGS LIST ---
        if (weatherLogs.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tracking sessions found.\nYour dashboard stats will update as soon as you log a hike!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(weatherLogs) { log ->
                    PremiumHistoryCard(
                        log = log,
                        onDeleteClick = {
                            coroutineScope.launch {
                                try {
                                    database.weatherLogDao().deleteLog(log)
                                    Toast.makeText(context, "🗑️ Session log cleared.", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error deleting log.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

// --- 📊 DASHBOARD COMPONENT COMPOSABLE ---
@Composable
fun DashboardCard(
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// --- 🗺️ PREMIUM LIFE-LOG CARD COMPONENT ---
@Composable
fun PremiumHistoryCard(log: WeatherLogEntity, onDeleteClick: () -> Unit) {
    val formattedDate = remember(log.timestamp) {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    val containsRain = log.condition.contains("rain", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Indicator Circle badge
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        color = if (containsRain) Color(0xFFEF4444) else Color(0xFF22C55E),
                        shape = RoundedCornerShape(50)
                    )
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.cityName, // Ini memaparkan nama trail asal (e.g. "UKM Loop")
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 🛠️ SELESAI UBAH: Papar info tracker jarak hiking & keadaan cuaca yang bermakna
                Text(
                    text = "Tracked: ${String.format(Locale.US, "%.1f", log.hikeDistance)} KM • ${log.temperature}°C (${log.condition})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "📡 Telemetry Context: Lat ${log.latitude} / Lon ${log.longitude}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                )
            }
        }
    }
}