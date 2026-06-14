package com.example.a212764_aniqah_drnazatul_project2

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
// Import tambahan untuk LocationHelper & Permissions
import com.example.a212764_aniqah_drnazatul_project2.location.LocationHelper
import com.example.a212764_aniqah_drnazatul_project2.data.Trail
import com.example.a212764_aniqah_drnazatul_project2.data.TrailDatabase
import com.example.a212764_aniqah_drnazatul_project2.data.TrailRepository
import com.example.a212764_aniqah_drnazatul_project2.data.TrailViewModel
import com.example.a212764_aniqah_drnazatul_project2.screens.ActivityScreen
import com.example.a212764_aniqah_drnazatul_project2.screens.DetailScreen
import com.example.a212764_aniqah_drnazatul_project2.screens.NavigationScreen
import com.example.a212764_aniqah_drnazatul_project2.screens.ProfileScreen
import com.example.a212764_aniqah_drnazatul_project2.screens.ReviewScreen
import com.example.a212764_aniqah_drnazatul_project2.screens.SavedScreen
import com.example.a212764_aniqah_drnazatul_project2.screens.WeatherScreen
import com.example.a212764_aniqah_drnazatul_project2.ui.theme.A212764_Aniqah_DrNazatul_Lab5Theme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

// 📐 UTILITY MATHEMATICS: Kira Jarak Real-Life GPS ke Koordinat Trail (Haversine Formula)
fun calculateDistanceInKM(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371 // Radius bumi dalam KM
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return r * c
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = TrailDatabase.getDatabase(applicationContext)
        val repository = TrailRepository(database.reviewDao())
        val viewModel = TrailViewModel(repository)

        setContent {
            A212764_Aniqah_DrNazatul_Lab5Theme {
                val navController = rememberNavController()

                Scaffold(
                    bottomBar = { BottomNavBar(navController) }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AppNavigation(navController, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController, viewModel: TrailViewModel) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController, viewModel) }

        composable("details") {
            DetailScreen(
                navController = navController,
                trail = viewModel.selectedTrail.value,
                viewModel = viewModel
            )
        }
        composable("saved") { SavedScreen(navController, viewModel) }
        composable("weather") { WeatherScreen() }
        composable("activity") { ActivityScreen() }

        composable("reviews_write") {
            ReviewScreen(
                navController = navController,
                trailId = viewModel.selectedTrail.value?.id ?: 1,
                viewModel = viewModel,
                isReadOnly = false
            )
        }
        composable("navigation_screen") {
            NavigationScreen(
                navController = navController,
                trail = viewModel.selectedTrail.value
            )
        }
        composable("profile") { ProfileScreen() }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: TrailViewModel) {
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }

    // 🛰️ Real-Life GPS Hardware Radar States
    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLon by remember { mutableStateOf<Double?>(null) }
    var isLocating by remember { mutableStateOf(false) }

    val locationHelper = remember { LocationHelper(context) }
    val locationPermissionState = rememberPermissionState(
        permission = Manifest.permission.ACCESS_FINE_LOCATION
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                "TrailFinder",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Explore the beauty of nature near you",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 🎯 TRIGGER SENSOR BUTTON: Guna GPS Real-Life Location
            Button(
                onClick = {
                    if (locationPermissionState.status.isGranted) {
                        isLocating = true
                        locationHelper.getCurrentLocation(
                            onLocationFetched = { lat, lon ->
                                userLat = lat
                                userLon = lon
                                isLocating = false
                                Toast.makeText(context, "📍 Location locked!", Toast.LENGTH_SHORT).show()
                            },
                            onFailure = {
                                isLocating = false
                                Toast.makeText(context, "GPS Signal failed.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        locationPermissionState.launchPermissionRequest()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isLocating) "Scanning GPS Hardware..." else "Find Trails Near Me")
            }

            // Live GPS Telemetry Badge
            if (userLat != null && userLon != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "🛰️ Active: ${String.format("%.4f", userLat)}, ${String.format("%.4f", userLon)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            SearchBar(text = searchText, onTextChange = { searchText = it })

            // 🔄 MOCKAPI LIVE SYNC LOADER INDICATOR
            if (viewModel.isLoadingTrails.value) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Syncing live trails data from MockAPI...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Nearby Trails",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- DYNAMIC SORTING & DISTANCE CALCULATION (GABUNGAN GPS + MOCKAPI) ---
        val nearbyTrails = remember(viewModel.allTrails, userLat, userLon) {
            val filtered = viewModel.allTrails.filter {
                it.title == "UKM Loop" || it.title == "MPKj Sports Complex"
            }
            if (userLat != null && userLon != null) {
                filtered.map { trail ->
                    val trailLat = trail.latitude?.toDoubleOrNull() ?: 2.9289
                    val trailLon = trail.longitude?.toDoubleOrNull() ?: 101.7801
                    val distance = calculateDistanceInKM(userLat!!, userLon!!, trailLat, trailLon)
                    Pair(trail, distance)
                }.sortedBy { it.second } // Auto-sort trail paling dekat ke depan
            } else {
                filtered.map { Pair(it, null) }
            }
        }

        val nearbyScrollState = rememberScrollState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(nearbyScrollState)
        ) {
            Spacer(modifier = Modifier.width(16.dp))

            nearbyTrails.forEach { (trail, distanceAway) ->
                Box(modifier = Modifier.wrapContentSize()) {
                    NearbyCard(trail, navController, viewModel)

                    // Papar live distance badge atas card kalau GPS active
                    if (distanceAway != null) {
                        Surface(
                            modifier = Modifier.padding(top = 12.dp, start = 12.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "📏 ${String.format("%.1f", distanceAway)} KM",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Recommended for you",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            viewModel.allTrails
                .filter { it.title.lowercase().contains(searchText.lowercase()) }
                .forEach { trailItem ->
                    TrailFullCard(trail = trailItem, navController = navController, viewModel = viewModel)
                }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun NearbyCard(trail: Trail, navController: NavController, viewModel: TrailViewModel) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(220.dp),
        shape = RoundedCornerShape(20.dp),
        onClick = {
            viewModel.selectedTrail.value = trail
            navController.navigate("details")
        }
    ) {
        Box {
            // 🛠️ FIX: Guna fallback drawable jika imageRes bernilai 0 atau tidak valid
            val imagePainter = if (trail.imageRes != 0) {
                painterResource(id = trail.imageRes)
            } else {
                painterResource(id = R.drawable.ukmloop) // Letak gambar default apps you kat sini
            }

            Image(
                painter = imagePainter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                            startY = 300f
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(trail.title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text(trail.location, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun SearchBar(text: String, onTextChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        placeholder = { Text("Search forest, hills...") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(50.dp),
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            Button(
                onClick = { },
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.padding(end = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text("Search")
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun TrailFullCard(trail: Trail, navController: NavController, viewModel: TrailViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val isSaved by trail.isSaved

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .animateContentSize(animationSpec = tween(400)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column {
            Box {
                // Cari Box Image dalam TrailFullCard, tukar bahagian Image jadi macam ni:
                val imagePainter = if (trail.imageRes != 0) {
                    painterResource(id = trail.imageRes)
                } else {
                    painterResource(id = R.drawable.ukmloop)
                }

                Image(
                    painter = imagePainter,
                    contentDescription = null,
                    modifier = Modifier.height(180.dp).fillMaxWidth(),
                    contentScale = ContentScale.Crop
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                ) {
                    IconButton(onClick = { trail.isSaved.value = !trail.isSaved.value }) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isSaved) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(trail.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(trail.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        color = when (trail.level) {
                            "Hard" -> MaterialTheme.colorScheme.error
                            "Moderate" -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.tertiary
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(trail.level, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("⭐ ${trail.rating}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        InfoItem("DISTANCE", trail.length)
                        InfoItem("ELEVATION", trail.elevation)
                        InfoItem("EST. TIME", trail.time)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.selectedTrail.value = trail
                            navController.navigate("details")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("View Trail Details")
                    }
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItems = listOf(
        Triple("Explore", Icons.Default.Search, "home"),
        Triple("Saved", Icons.Default.Favorite, "saved"),
        Triple("Weather", Icons.Default.Cloud, "weather"),
        Triple("Activity", Icons.Default.List, "activity"),
        Triple("Profile", Icons.Default.Person, "profile")
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        navItems.forEach { (label, icon, route) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (currentRoute == route) FontWeight.Bold else FontWeight.Normal
                    )
                },
                icon = { Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(24.dp)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            )
        }
    }
}