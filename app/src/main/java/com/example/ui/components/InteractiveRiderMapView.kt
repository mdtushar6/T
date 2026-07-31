package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

enum class MapStyleType { GOOGLE_DEFAULT, SATELLITE, NIGHT_RIDE, TERRAIN }

data class FriendRiderMarker(
    val id: String,
    val name: String,
    val bikeModel: String,
    val speedKmh: Int,
    val distanceKm: Float,
    val isOnline: Boolean,
    val statusText: String,
    val posXRatio: Float,
    val posYRatio: Float
)

@Composable
fun InteractiveRiderMapView(
    modifier: Modifier = Modifier,
    tourTitle: String? = "Dhaka to Cox's Bazar Highway Cruise",
    startPoint: String = "Tejgaon Flyover, Dhaka",
    endPoint: String = "Marine Drive, Cox's Bazar",
    friendsOnRoad: List<FriendRiderMarker> = listOf(
        FriendRiderMarker("1", "Shakib Al Biker", "Yamaha R15M V4", 78, 2.4f, true, "Cruising ahead", 0.45f, 0.40f),
        FriendRiderMarker("2", "Anik Rider", "Kawasaki Ninja 300", 82, 5.1f, true, "Fueling at Bhairab", 0.62f, 0.52f),
        FriendRiderMarker("3", "Farhana Moto", "Suzuki Gixxer SF250", 65, 8.7f, true, "Rest stop near Comilla", 0.30f, 0.65f),
        FriendRiderMarker("4", "Rahat Highway", "KTM RC 200", 90, 12.3f, false, "Offline • Cox's Bazar", 0.85f, 0.80f)
    ),
    onPingFriend: (FriendRiderMarker) -> Unit = {}
) {
    var selectedStyle by remember { mutableStateOf(MapStyleType.NIGHT_RIDE) }
    var selectedFriend by remember { mutableStateOf<FriendRiderMarker?>(friendsOnRoad.firstOrNull()) }
    var isTrafficOverlayActive by remember { mutableStateOf(true) }
    var zoomLevel by remember { mutableFloatStateOf(1f) }

    // Pulsing animation for active GPS marker
    val infiniteTransition = rememberInfiniteTransition(label = "mapPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BikerOrangePrimary.copy(alpha = 0.4f))
    ) {
        Column {
            // Map Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Map,
                        contentDescription = "Google Maps API",
                        tint = BikerOrangePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Google Maps • Live Tour & Rider Map",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (tourTitle != null) {
                            Text(
                                text = tourTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = BikerAmberSecondary
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            selectedStyle = when (selectedStyle) {
                                MapStyleType.NIGHT_RIDE -> MapStyleType.GOOGLE_DEFAULT
                                MapStyleType.GOOGLE_DEFAULT -> MapStyleType.SATELLITE
                                MapStyleType.SATELLITE -> MapStyleType.TERRAIN
                                MapStyleType.TERRAIN -> MapStyleType.NIGHT_RIDE
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = when (selectedStyle) {
                                MapStyleType.NIGHT_RIDE -> Icons.Default.NightsStay
                                MapStyleType.GOOGLE_DEFAULT -> Icons.Default.Map
                                MapStyleType.SATELLITE -> Icons.Default.Satellite
                                MapStyleType.TERRAIN -> Icons.Default.Terrain
                            },
                            contentDescription = "Map Style",
                            tint = BikerOrangePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { isTrafficOverlayActive = !isTrafficOverlayActive },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Traffic,
                            contentDescription = "Traffic Layer",
                            tint = if (isTrafficOverlayActive) BikerNeonGreen else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Interactive Map Canvas Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(0.dp))
            ) {
                val mapBgColor = when (selectedStyle) {
                    MapStyleType.NIGHT_RIDE -> Color(0xFF0F172A)
                    MapStyleType.GOOGLE_DEFAULT -> Color(0xFFE2E8F0)
                    MapStyleType.SATELLITE -> Color(0xFF06141D)
                    MapStyleType.TERRAIN -> Color(0xFF1E293B)
                }

                val routePathColor = when (selectedStyle) {
                    MapStyleType.NIGHT_RIDE -> BikerOrangePrimary
                    MapStyleType.GOOGLE_DEFAULT -> Color(0xFF2563EB)
                    MapStyleType.SATELLITE -> BikerNeonGreen
                    MapStyleType.TERRAIN -> BikerAmberSecondary
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw Map Background Grid Lines
                    drawRect(color = mapBgColor)

                    val gridColor = Color.White.copy(alpha = if (selectedStyle == MapStyleType.NIGHT_RIDE) 0.06f else 0.15f)
                    val step = 40f
                    var x = 0f
                    while (x < w) {
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < h) {
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                        y += step
                    }

                    // Draw Simulated Highway / Arterial Roads
                    val secondaryRoadPath = Path().apply {
                        moveTo(0f, h * 0.3f)
                        quadraticTo(w * 0.4f, h * 0.2f, w, h * 0.6f)
                    }
                    drawPath(
                        path = secondaryRoadPath,
                        color = Color.Gray.copy(alpha = 0.3f),
                        style = Stroke(width = 4f)
                    )

                    // Draw Tour Highway Route Line
                    val tourRoutePath = Path().apply {
                        moveTo(w * 0.15f, h * 0.25f) // Start Point
                        cubicTo(
                            w * 0.35f, h * 0.15f,
                            w * 0.45f, h * 0.65f,
                            w * 0.85f, h * 0.80f  // End Point
                        )
                    }

                    // Draw Route Outer Glow & Line
                    drawPath(
                        path = tourRoutePath,
                        color = routePathColor.copy(alpha = 0.3f),
                        style = Stroke(width = 12f * zoomLevel)
                    )
                    drawPath(
                        path = tourRoutePath,
                        color = routePathColor,
                        style = Stroke(width = 5f * zoomLevel)
                    )

                    // Draw Traffic congestion highlights if active
                    if (isTrafficOverlayActive) {
                        val trafficPath = Path().apply {
                            moveTo(w * 0.40f, h * 0.42f)
                            lineTo(w * 0.52f, h * 0.58f)
                        }
                        drawPath(
                            path = trafficPath,
                            color = Color(0xFFEF4444), // Heavy traffic red
                            style = Stroke(width = 7f)
                        )
                    }

                    // Draw Start Pin
                    val startX = w * 0.15f
                    val startY = h * 0.25f
                    drawCircle(color = BikerNeonGreen, radius = 8f, center = Offset(startX, startY))
                    drawCircle(color = Color.White, radius = 4f, center = Offset(startX, startY))

                    // Draw End Destination Pin
                    val endX = w * 0.85f
                    val endY = h * 0.80f
                    drawCircle(color = BikerOrangePrimary, radius = 10f, center = Offset(endX, endY))
                    drawCircle(color = Color.White, radius = 5f, center = Offset(endX, endY))

                    // Draw User's Current GPS Location Marker with Pulse
                    val myX = w * 0.38f
                    val myY = h * 0.32f
                    drawCircle(
                        color = BikerOrangePrimary.copy(alpha = 0.25f),
                        radius = pulseRadius,
                        center = Offset(myX, myY)
                    )
                    drawCircle(color = Color.White, radius = 9f, center = Offset(myX, myY))
                    drawCircle(color = BikerOrangePrimary, radius = 6f, center = Offset(myX, myY))

                    // Draw Friends Markers
                    friendsOnRoad.forEach { friend ->
                        val fx = w * friend.posXRatio
                        val fy = h * friend.posYRatio
                        val isSelected = (friend.id == selectedFriend?.id)

                        val markerColor = if (friend.isOnline) BikerNeonGreen else Color.Gray

                        if (isSelected) {
                            drawCircle(color = BikerAmberSecondary.copy(alpha = 0.4f), radius = 18f, center = Offset(fx, fy))
                        }

                        drawCircle(color = Color.Black, radius = 10f, center = Offset(fx, fy))
                        drawCircle(color = markerColor, radius = 7f, center = Offset(fx, fy))
                    }
                }

                // Overlay UI Badges (Live Compass, Watermark, Recenter, Friends Pin overlay)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BikerNeonGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GPS 1.2m Accuracy • ${friendsOnRoad.count { it.isOnline }} Friends Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    }
                }

                // Zoom & Recenter Map Floating Buttons
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = { zoomLevel = (zoomLevel + 0.2f).coerceAtMost(2f) },
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = BikerOrangePrimary)
                    }
                    SmallFloatingActionButton(
                        onClick = { zoomLevel = (zoomLevel - 0.2f).coerceAtLeast(0.6f) },
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = BikerOrangePrimary)
                    }
                    SmallFloatingActionButton(
                        onClick = { selectedFriend = friendsOnRoad.firstOrNull() },
                        containerColor = BikerOrangePrimary
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "Recenter", tint = Color.White)
                    }
                }
            }

            // Friends On Road Radar Drawer Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp)
            ) {
                Text(
                    text = "👥 Active Friends On Highway • আশেপাশের রাইডার বন্ধু",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikerOrangePrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(friendsOnRoad) { friend ->
                        val isSelected = (friend.id == selectedFriend?.id)

                        Surface(
                            onClick = { selectedFriend = friend },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) BikerOrangePrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) BikerOrangePrimary else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(DarkBackground)
                                        .border(1.dp, if (friend.isOnline) BikerNeonGreen else Color.Gray, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = friend.name.take(1),
                                        fontWeight = FontWeight.Bold,
                                        color = BikerOrangePrimary
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = friend.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (friend.isOnline) BikerNeonGreen else Color.Gray)
                                        )
                                    }

                                    Text(
                                        text = "${friend.bikeModel} • ${friend.speedKmh} km/h",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray,
                                        fontSize = 10.sp
                                    )

                                    Text(
                                        text = "📍 ${friend.distanceKm} km away",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BikerAmberSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Friend Details Action Card
                if (selectedFriend != null) {
                    val f = selectedFriend!!
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, BikerOrangePrimary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Rider: ${f.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${f.statusText} • Speed: ${f.speedKmh} km/h",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BikerNeonGreen
                                )
                            }

                            Button(
                                onClick = { onPingFriend(f) },
                                colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Sensors, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ping Rider", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
