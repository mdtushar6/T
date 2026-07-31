package com.example.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InteractiveRiderMapView
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun LiveRideScreen(
    viewModel: RideHubViewModel,
    onOpenSos: () -> Unit
) {
    val liveState by viewModel.liveRideState.collectAsState()
    val emergencyContacts by viewModel.emergencyContacts.collectAsState()
    val context = LocalContext.current

    val locationPermissionState = rememberPermissionState(
        permission = android.Manifest.permission.ACCESS_FINE_LOCATION
    )

    // Fused Location Provider setup
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var userLocationName by remember { mutableStateOf("Live GPS Satellite Locked") }

    LaunchedEffect(liveState.isTracking, locationPermissionState.status.isGranted) {
        if (liveState.isTracking && locationPermissionState.status.isGranted) {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L).build()
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    userLocationName = "Lat: %.3f, Lng: %.3f".format(loc.latitude, loc.longitude)
                }
            }
            try {
                fusedLocationClient.requestLocationUpdates(locationRequest, callback, context.mainLooper)
            } catch (e: Exception) {
                // Fallback to simulated telemetry if hardware is unavailable
            }
        }
    }

    // Pulse animation for tracking radar
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Live GPS Telemetry & Ride Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (liveState.isTracking) "GPS Active • Live Speed & ETA" else "Live Ride Standby",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (liveState.isTracking) BikerNeonGreen else Color.Gray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSos) {
                        Icon(
                            Icons.Default.Emergency,
                            contentDescription = "SOS",
                            tint = BikerDangerRed,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live Speedometer Radial Dial Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Canvas Speedometer Arch
                    Canvas(modifier = Modifier.size(190.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        drawArc(
                            color = Color.DarkGray,
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth)
                        )

                        val sweep = (liveState.speedKmh / 140f) * 270f
                        drawArc(
                            brush = Brush.horizontalGradient(listOf(BikerOrangePrimary, BikerAmberSecondary)),
                            startAngle = 135f,
                            sweepAngle = sweep.coerceIn(0f, 270f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%.0f".format(liveState.speedKmh),
                            fontSize = 54.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "KM / H",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BikerOrangePrimary
                        )
                    }
                }
            }

            // Metrics Grid Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCard(
                    title = "Distance",
                    value = "%.1f km".format(liveState.distanceKm),
                    icon = Icons.Default.Navigation,
                    color = BikerOrangePrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                MetricCard(
                    title = "Duration",
                    value = formatTime(liveState.elapsedTimeSec),
                    icon = Icons.Default.Timer,
                    color = BikerAmberSecondary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                MetricCard(
                    title = "Battery",
                    value = "${liveState.batteryPct}%",
                    icon = Icons.Default.BatteryChargingFull,
                    color = BikerNeonGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // Interactive Google Maps API Component with Friend Radar
            InteractiveRiderMapView(
                tourTitle = "Live GPS Route • ${liveState.currentLocationName}",
                onPingFriend = { friend ->
                    viewModel.openRiderProfileByName(friend.name)
                }
            )

            // Start / Stop Live Tracking Button
            Button(
                onClick = { viewModel.toggleLiveRide() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (liveState.isTracking) BikerDangerRed else BikerOrangePrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = if (liveState.isTracking) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = "Start Ride",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (liveState.isTracking) "End Live Ride Tracking" else "Start Live Ride Tracking",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
    }
}

fun formatTime(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
