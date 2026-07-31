package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TourPlanEntity
import com.example.ui.components.InteractiveRiderMapView
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToursScreen(
    viewModel: RideHubViewModel,
    onOpenCreateTour: () -> Unit,
    onAskAiTourPlanner: () -> Unit,
    onStartRouteTracking: (startPoint: String, endPoint: String) -> Unit = { _, _ -> }
) {
    val tours by viewModel.tours.collectAsState()
    var showTripPlanner by remember { mutableStateOf(false) }

    // Tour Filter States
    var selectedDifficultyFilter by remember { mutableStateOf("All") } // "All", "Easy", "Moderate", "Hardcore"
    var selectedDistanceFilter by remember { mutableStateOf("Any Distance") } // "Any Distance", "<100 km", "100-300 km", ">300 km"
    var selectedDateFilter by remember { mutableStateOf("Any Date") } // "Any Date", "August 2026", "September 2026"
    var showFilterOptions by remember { mutableStateOf(true) }

    val filteredTours = remember(tours, selectedDifficultyFilter, selectedDistanceFilter, selectedDateFilter) {
        tours.filter { tour ->
            val matchesDifficulty = when (selectedDifficultyFilter) {
                "Easy" -> tour.difficulty.equals("Easy", ignoreCase = true)
                "Moderate" -> tour.difficulty.equals("Moderate", ignoreCase = true)
                "Hardcore" -> tour.difficulty.equals("Hardcore", ignoreCase = true)
                else -> true
            }
            val matchesDistance = when (selectedDistanceFilter) {
                "<100 km" -> tour.totalKm < 100
                "100-300 km" -> tour.totalKm in 100..300
                ">300 km" -> tour.totalKm > 300
                else -> true
            }
            val matchesDate = when (selectedDateFilter) {
                "August 2026" -> tour.date.contains("Aug", ignoreCase = true) || tour.date.contains("08", ignoreCase = true)
                "September 2026" -> tour.date.contains("Sep", ignoreCase = true) || tour.date.contains("09", ignoreCase = true)
                else -> true
            }
            matchesDifficulty && matchesDistance && matchesDate
        }
    }

    if (showTripPlanner) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showTripPlanner = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize()) {
                TripPlannerScreen(
                    viewModel = viewModel,
                    onStartRouteTracking = { start, end ->
                        showTripPlanner = false
                        onStartRouteTracking(start, end)
                    },
                    onDismiss = { showTripPlanner = false }
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Tour & Ride Planner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Join Highway Runs & Group Expeditions",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerOrangePrimary
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { showTripPlanner = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.Route,
                            contentDescription = "Trip Planner",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Trip Planner",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = onAskAiTourPlanner,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "AI Planner",
                            tint = BikerAmberSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI Route",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerAmberSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenCreateTour,
                containerColor = BikerOrangePrimary,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.AddLocationAlt, contentDescription = "Create Tour") },
                text = { Text("Plan Tour") }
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
            // Featured Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_biker_1785437438109),
                            contentDescription = "Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f))
                        )
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .align(Alignment.BottomStart)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BikerOrangePrimary
                            ) {
                                Text(
                                    text = "Featured Tour",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Grand Padma Bridge Expressway Run",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Google Maps Live Tour & Friend Location Map
            item {
                InteractiveRiderMapView(
                    tourTitle = "Google Maps API • Live Friend Radar & Highway Route",
                    onPingFriend = { friend ->
                        viewModel.openRiderProfileByName(friend.name)
                    }
                )
            }

            // Tour Search & Filter Interface
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, BikerOrangePrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Filter",
                                    tint = BikerOrangePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Filter Rides (দূরত্ব, তারিখ ও কাঠিন্য)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row {
                                if (selectedDifficultyFilter != "All" || selectedDistanceFilter != "Any Distance" || selectedDateFilter != "Any Date") {
                                    TextButton(
                                        onClick = {
                                            selectedDifficultyFilter = "All"
                                            selectedDistanceFilter = "Any Distance"
                                            selectedDateFilter = "Any Date"
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Reset", color = BikerDangerRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                IconButton(
                                    onClick = { showFilterOptions = !showFilterOptions },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showFilterOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = "Toggle Filter",
                                        tint = BikerOrangePrimary
                                    )
                                }
                            }
                        }

                        if (showFilterOptions) {
                            Spacer(modifier = Modifier.height(10.dp))

                            // 1. Distance Filter
                            Text(
                                text = "📏 Distance (রাইডের দূরত্ব):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikerOrangePrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Any Distance", "<100 km", "100-300 km", ">300 km").forEach { dist ->
                                    val isSel = (selectedDistanceFilter == dist)
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedDistanceFilter = dist },
                                        label = { Text(dist, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BikerOrangePrimary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // 2. Difficulty Level Filter
                            Text(
                                text = "⚡ Difficulty Level (রাইডের ধরন):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikerAmberSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("All", "Easy", "Moderate", "Hardcore").forEach { diff ->
                                    val isSel = (selectedDifficultyFilter == diff)
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedDifficultyFilter = diff },
                                        label = { Text(diff, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = when (diff) {
                                                "Hardcore" -> BikerDangerRed
                                                "Moderate" -> BikerAmberSecondary
                                                "Easy" -> BikerNeonGreen
                                                else -> BikerOrangePrimary
                                            },
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // 3. Date Filter
                            Text(
                                text = "📅 Date / Schedule (তারিখ):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BikerNeonGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Any Date", "August 2026", "September 2026").forEach { dt ->
                                    val isSel = (selectedDateFilter == dt)
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedDateFilter = dt },
                                        label = { Text(dt, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BikerNeonGreen,
                                            selectedLabelColor = Color.Black
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Tours Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Community Rides (${filteredTours.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    if (filteredTours.size < tours.size) {
                        Text(
                            text = "Showing ${filteredTours.size} of ${tours.size} tours",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerAmberSecondary
                        )
                    }
                }
            }

            // List of Tours
            if (filteredTours.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.FilterAltOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No rides match your filter criteria.", fontWeight = FontWeight.Bold)
                            Text("Try resetting filters or adjusting distance/difficulty.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    selectedDifficultyFilter = "All"
                                    selectedDistanceFilter = "Any Distance"
                                    selectedDateFilter = "Any Date"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                            ) {
                                Text("Reset All Filters")
                            }
                        }
                    }
                }
            } else {
                items(filteredTours, key = { it.id }) { tour ->
                    TourCard(
                        tour = tour,
                        onToggleJoin = { viewModel.toggleJoinTour(tour) },
                        onOpenOrganizerProfile = { viewModel.openRiderProfileByName(tour.organizerName) }
                    )
                }
            }
        }
    }
}

@Composable
fun TourCard(
    tour: TourPlanEntity,
    onToggleJoin: () -> Unit,
    onOpenOrganizerProfile: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (tour.difficulty) {
                        "Hardcore" -> BikerDangerRed.copy(alpha = 0.2f)
                        "Moderate" -> BikerAmberSecondary.copy(alpha = 0.2f)
                        else -> BikerNeonGreen.copy(alpha = 0.2f)
                    }
                ) {
                    Text(
                        text = "${tour.difficulty} Difficulty",
                        style = MaterialTheme.typography.labelSmall,
                        color = when (tour.difficulty) {
                            "Hardcore" -> BikerDangerRed
                            "Moderate" -> BikerAmberSecondary
                            else -> BikerNeonGreen
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "${tour.joinedRidersCount}/${tour.maxRiders} Riders",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikerOrangePrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tour.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Route Details
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Place,
                    contentDescription = "Start",
                    tint = BikerOrangePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${tour.startLocation} ➔ ${tour.endLocation}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Event,
                        contentDescription = "Date",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${tour.date} @ ${tour.time}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "Est. ৳ ${tour.estimatedBudgetBdt} BDT",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BikerAmberSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Organizer & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BikerOrangePrimary.copy(alpha = 0.1f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenOrganizerProfile() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Host",
                            tint = BikerOrangePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${tour.organizerName} • 💬 চ্যাট",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerOrangePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = onToggleJoin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tour.isJoinedByMe) DarkSurfaceVariant else BikerOrangePrimary,
                        contentColor = if (tour.isJoinedByMe) BikerOrangePrimary else Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (tour.isJoinedByMe) Icons.Default.Check else Icons.Default.GroupAdd,
                        contentDescription = "Join",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (tour.isJoinedByMe) "Joined" else "Join Ride")
                }
            }
        }
    }
}
