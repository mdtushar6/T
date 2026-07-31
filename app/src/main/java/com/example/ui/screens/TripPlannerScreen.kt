package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel

data class Waypoint(
    val id: Int,
    val name: String,
    val type: String, // "Start", "Stop", "Destination"
    val isFuelStop: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripPlannerScreen(
    viewModel: RideHubViewModel,
    onStartRouteTracking: (startPoint: String, endPoint: String) -> Unit,
    onDismiss: () -> Unit = {}
) {
    var startWaypoint by remember { mutableStateOf("Dhaka - Tejgaon Flyover") }
    var destinationWaypoint by remember { mutableStateOf("Sylhet - Jaflong Highway Point") }
    var waypointsList by remember {
        mutableStateOf(
            listOf(
                Waypoint(1, "Dhaka - Tejgaon Flyover", "Start"),
                Waypoint(2, "Bhairab Highway Bridge (Rest & Fuel)", "Stop", isFuelStop = true),
                Waypoint(3, "Sreemangal Tea Gardens Overlook", "Stop"),
                Waypoint(4, "Sylhet - Jaflong Highway Point", "Destination")
            )
        )
    }

    var newWaypointText by remember { mutableStateOf("") }
    var showAddWaypointDialog by remember { mutableStateOf(false) }

    // Calculated route statistics
    val totalDistanceKm = remember(waypointsList) { waypointsList.size * 68.5f }
    val totalElevationGainM = remember(waypointsList) { waypointsList.size * 180 }
    val estFuelLiters = remember(totalDistanceKm) { totalDistanceKm / 42.5f } // 42.5 km/l CBR 150R
    val estTimeHours = remember(totalDistanceKm) { totalDistanceKm / 65f }

    // Elevation Profile Data Points (Distance in km vs Altitude in meters)
    val elevationDataPoints = remember(waypointsList) {
        listOf(
            0f to 15f,
            45f to 35f,
            90f to 120f,
            135f to 280f,
            180f to 190f,
            225f to 340f,
            270f to 110f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "📍 Waypoint Bike Trip Planner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Route Waypoints, Elevation Profile & Fuel Estimates",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerAmberSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Waypoint Inputs Header Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ROUTE WAYPOINTS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikerOrangePrimary,
                                letterSpacing = 1.sp
                            )
                            IconButton(onClick = { showAddWaypointDialog = true }) {
                                Icon(Icons.Default.AddLocation, contentDescription = "Add Waypoint", tint = BikerOrangePrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Starting Point Input
                        OutlinedTextField(
                            value = startWaypoint,
                            onValueChange = {
                                startWaypoint = it
                                waypointsList = waypointsList.toMutableList().apply {
                                    if (isNotEmpty()) this[0] = this[0].copy(name = it)
                                }
                            },
                            label = { Text("Starting Location (Start Waypoint)") },
                            leadingIcon = { Icon(Icons.Default.TripOrigin, contentDescription = null, tint = BikerNeonGreen) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Destination Input
                        OutlinedTextField(
                            value = destinationWaypoint,
                            onValueChange = {
                                destinationWaypoint = it
                                waypointsList = waypointsList.toMutableList().apply {
                                    if (isNotEmpty()) this[lastIndex] = this[lastIndex].copy(name = it)
                                }
                            },
                            label = { Text("Ending Location (Destination Waypoint)") },
                            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = BikerDangerRed) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Intermediate Stop List
                        Text(
                            text = "Intermediate Stops (${waypointsList.size - 2})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        waypointsList.forEachIndexed { index, wp ->
                            if (index != 0 && index != waypointsList.lastIndex) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DarkSurfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                if (wp.isFuelStop) Icons.Default.LocalGasStation else Icons.Default.Room,
                                                contentDescription = null,
                                                tint = BikerAmberSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = wp.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                waypointsList = waypointsList.toMutableList().apply { removeAt(index) }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Route Metrics Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        title = "EST. DISTANCE",
                        value = "%.1f km".format(totalDistanceKm),
                        icon = Icons.Default.Route,
                        color = BikerOrangePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "ELEVATION GAIN",
                        value = "${totalElevationGainM}m",
                        icon = Icons.Default.Landscape,
                        color = BikerAmberSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "EST. FUEL",
                        value = "%.1f L".format(estFuelLiters),
                        icon = Icons.Default.LocalGasStation,
                        color = BikerNeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Canvas Visualization Graph: Distance & Elevation Profile
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ELEVATION & ALTITUDE PROFILE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BikerAmberSecondary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Max Altitude: 340m • Grade: 6.2%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BikerOrangePrimary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Live Canvas Telemetry",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BikerOrangePrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Canvas Chart (Elevation Profile vs Distance)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF141517))
                                .padding(12.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                val maxAlt = 400f
                                val maxDist = 270f

                                // Grid Lines
                                val gridColor = Color(0xFF2D3035)
                                for (i in 1..3) {
                                    val y = h * (i / 4f)
                                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                                }

                                // Plot Line & Fill
                                val fillPath = Path()
                                val strokePath = Path()

                                elevationDataPoints.forEachIndexed { i, pt ->
                                    val x = (pt.first / maxDist) * w
                                    val y = h - ((pt.second / maxAlt) * h)

                                    if (i == 0) {
                                        strokePath.moveTo(x, y)
                                        fillPath.moveTo(x, h)
                                        fillPath.lineTo(x, y)
                                    } else {
                                        strokePath.lineTo(x, y)
                                        fillPath.lineTo(x, y)
                                    }
                                }

                                fillPath.lineTo(w, h)
                                fillPath.close()

                                // Draw Gradient Fill Under Curve
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            BikerOrangePrimary.copy(alpha = 0.45f),
                                            BikerAmberSecondary.copy(alpha = 0.05f)
                                        )
                                    )
                                )

                                // Draw Main Elevation Curve Line
                                drawPath(
                                    path = strokePath,
                                    color = BikerOrangePrimary,
                                    style = Stroke(width = 6f)
                                )

                                // Draw Data Point Indicators
                                elevationDataPoints.forEach { pt ->
                                    val x = (pt.first / maxDist) * w
                                    val y = h - ((pt.second / maxAlt) * h)
                                    drawCircle(BikerAmberSecondary, radius = 6f, center = Offset(x, y))
                                    drawCircle(Color.White, radius = 3f, center = Offset(x, y))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0 km (Dhaka)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("135 km (Tea Gardens)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("270 km (Sylhet)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }
            }

            // Start Navigation / Sync to Live Ride Button
            item {
                Button(
                    onClick = {
                        onStartRouteTracking(startWaypoint, destinationWaypoint)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = "Start", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "START LIVE RIDE NAVIGATION 🏍️",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showAddWaypointDialog) {
        AlertDialog(
            onDismissRequest = { showAddWaypointDialog = false },
            title = { Text("➕ Add Waypoint Stop") },
            text = {
                Column {
                    Text("Enter location name or stop description (e.g. Bhairab Tea Corner, Gas Station)")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newWaypointText,
                        onValueChange = { newWaypointText = it },
                        label = { Text("Waypoint Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newWaypointText.isNotBlank()) {
                            waypointsList = waypointsList.toMutableList().apply {
                                add(size - 1, Waypoint(size + 1, newWaypointText, "Stop"))
                            }
                            newWaypointText = ""
                            showAddWaypointDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Text("Add Stop")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddWaypointDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            Text(text = title, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color.Gray)
        }
    }
}
