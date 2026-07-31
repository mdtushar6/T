package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CommunityPostEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel
import com.example.ui.viewmodel.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    viewModel: RideHubViewModel,
    onOpenAiAssistant: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenCreatePost: () -> Unit
) {
    val posts by viewModel.posts.collectAsState()
    val weather by viewModel.weatherCondition.collectAsState()
    val dailyClaimed by viewModel.dailyCheckInClaimed.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val nearbyRiders by viewModel.nearbyRiders.collectAsState()
    val selectedChatRider by viewModel.selectedChatRider.collectAsState()
    val verificationStatus by viewModel.verificationStatus.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    var showUnverifiedWarningDialog by remember { mutableStateOf(false) }

    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Ride Story", "Hazard Alert", "Meetup", "Question")

    val filteredPosts = remember(posts, selectedCategory) {
        if (selectedCategory == "All") posts else posts.filter { it.category == selectedCategory }
    }

    if (selectedChatRider != null) {
        RiderChatDialog(
            rider = selectedChatRider!!,
            viewModel = viewModel,
            onDismiss = { viewModel.selectChatRider(null) }
        )
    }

    if (showUnverifiedWarningDialog) {
        AlertDialog(
            onDismissRequest = { showUnverifiedWarningDialog = false },
            title = {
                Text("🔒 Verification Required • ভেরিফিকেশন প্রয়োজন", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Unverified riders can browse posts, tours, community, and marketplace items, but cannot create posts or join tours until AI Verification is completed.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "অ্যাকাউন্ট ভেরিফিকেশন সম্পন্ন না করে পোস্ট তৈরি, ট্যুরে জয়েন বা মার্কেটপ্লেসে যুক্ত হওয়া যাবে না। অনুগ্রহ করে NID ও বাইক রেজিস্ট্রেশন দিয়ে ভেরিফিকেশন সম্পন্ন করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUnverifiedWarningDialog = false
                        // Triggers AI verify
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                ) {
                    Text("🛡️ Verify Account Now • ভেরিফাই করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnverifiedWarningDialog = false }) {
                    Text("Later • পরে")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = BikerOrangePrimary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.TwoWheeler,
                                    contentDescription = "RideHub",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "RideHub",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "BikerVerse BD Community",
                                style = MaterialTheme.typography.labelSmall,
                                color = BikerOrangePrimary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleThemeMode() }) {
                        Icon(
                            imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.WbSunny else Icons.Default.NightsStay,
                            contentDescription = "Toggle Theme (Light/Dark)",
                            tint = if (themeMode == ThemeMode.DARK) BikerAmberSecondary else BikerOrangePrimary
                        )
                    }
                    IconButton(onClick = onOpenAiAssistant) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = BikerAmberSecondary
                        )
                    }
                    IconButton(onClick = onOpenSos) {
                        Icon(
                            Icons.Default.Emergency,
                            contentDescription = "Emergency SOS",
                            tint = BikerDangerRed
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (verificationStatus == "Verified Rider") {
                        onOpenCreatePost()
                    } else {
                        showUnverifiedWarningDialog = true
                    }
                },
                containerColor = BikerOrangePrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Post")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // High Density Profile Top Header Bar (Rashedul Islam / Tanvir Ahmed)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = BikerOrangePrimary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "RI",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile?.name ?: "Rashedul Islam",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = "Verified Rider",
                                    tint = Color(0xFF2196F3),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "PRO RIDER • LEVEL ${profile?.level ?: 42}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BikerAmberSecondary.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, BikerAmberSecondary.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "1,240 XP",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BikerAmberSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BikerDangerRed.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, BikerDangerRed.copy(alpha = 0.4f)),
                            modifier = Modifier.clickable { onOpenSos() }
                        ) {
                            Text(
                                text = "SOS",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BikerDangerRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // LIVE TOUR: SYLHET EXPRESS Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16181A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "LIVE TOUR: SYLHET EXPRESS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BikerAmberSecondary,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "128.4",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "KM",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = "DISTANCE COVERED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "03:42:12",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BikerAmberSecondary
                                )
                                Text(
                                    text = "RIDE TIME",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress Bar Line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.DarkGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.65f)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(BikerOrangePrimary, BikerAmberSecondary)
                                        )
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Dhaka", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(text = "65% Complete", style = MaterialTheme.typography.labelSmall, color = BikerOrangePrimary, fontWeight = FontWeight.Bold)
                            Text(text = "Sylhet", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }
            }

            // MY GARAGE & FUEL STATS Side-by-Side Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Garage Card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "MY GARAGE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BikerNeonGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BikerNeonGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Honda CBR 150R",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "TR-4290 • 14,200 km",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Oil Life", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(text = "240 KM left", style = MaterialTheme.typography.labelSmall, color = BikerOrangePrimary, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.LightGray.copy(alpha = 0.3f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.2f)
                                        .background(BikerOrangePrimary)
                                )
                            }
                        }
                    }

                    // Fuel Stats Card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "FUEL STATS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "42.5",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "km/l",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text(
                                text = "AVG EFFICIENCY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Mini Bar Chart
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val bars = listOf(0.4f, 0.6f, 1f, 0.8f, 0.9f)
                                bars.forEach { h ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(h)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(BikerAmberSecondary)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Nearby Riders Section with Chat Option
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
                                text = "Nearby Riders",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "View Map",
                                style = MaterialTheme.typography.labelSmall,
                                color = BikerOrangePrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { /* open map */ }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        nearbyRiders.forEach { rider ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = BikerOrangePrimary.copy(alpha = 0.15f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = rider.name.take(2).uppercase(),
                                                fontWeight = FontWeight.Bold,
                                                color = BikerOrangePrimary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = rider.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${rider.distanceKm} • ${rider.bikeModel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                Button(
                                    onClick = { viewModel.selectChatRider(rider) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DarkSurfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Chat",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (rider != nearbyRiders.last()) {
                                Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            // Weather & Wind Safety Widget
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.WbSunny,
                                contentDescription = "Weather",
                                tint = BikerAmberSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Rider Weather Advisory",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = weather,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.askAiAssistant("How is current road weather for highway riding?") }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Weather", tint = Color.Gray)
                        }
                    }
                }
            }

            // Daily Check-In Reward Widget
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(BikerAmberSecondary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.MonetizationOn,
                                    contentDescription = "Coins",
                                    tint = BikerAmberSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Daily Rider Reward",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (dailyClaimed) "Already claimed for today! +50 Coins" else "Claim 50 Coins & 100 XP today",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.claimDailyReward() },
                            enabled = !dailyClaimed,
                            colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                        ) {
                            Text(if (dailyClaimed) "Claimed" else "Claim")
                        }
                    }
                }
            }

            // Stories / Reel Avatars Row
            item {
                Column {
                    Text(
                        text = "Rider Stories & Clubs",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .border(2.dp, BikerOrangePrimary, CircleShape)
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .clickable { onOpenCreatePost() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = "Add Story", tint = BikerOrangePrimary)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("My Story", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        items(listOf("Apex Predators BD", "Sylhet Bikers", "Yamaha MT Club", "Hill Riders", "Pulsar Squad")) { clubName ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_rider_avatar_1785437464733),
                                    contentDescription = clubName,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .border(2.dp, BikerAmberSecondary, CircleShape)
                                        .padding(3.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = clubName,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Facebook Style Post Creation Bar
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenCreatePost() }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BikerOrangePrimary,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "RI",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = DarkSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "What's on your mind, Rashedul? / আপনার মনে কি আছে?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Divider(color = Color.Gray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.clickable { onOpenCreatePost() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = "Photo", tint = BikerNeonGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Photo / ফটো", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            }

                            Row(
                                modifier = Modifier.clickable { onOpenCreatePost() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Place, contentDescription = "Check-in", tint = BikerOrangePrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Check-in", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            }

                            Row(
                                modifier = Modifier.clickable { onOpenCreatePost() },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.InsertEmoticon, contentDescription = "Feeling", tint = BikerAmberSecondary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Feeling", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        FilterChip(
                            selected = (selectedCategory == category),
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BikerOrangePrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Feed Posts List
            items(filteredPosts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    onLikeToggle = { viewModel.toggleLike(post) },
                    onAddComment = { comment -> viewModel.incrementCommentCount(post.id) },
                    onOpenProfile = { viewModel.openRiderProfileByName(post.authorName, post.bikeTag) }
                )
            }
        }
    }
}

@Composable
fun PostCard(
    post: CommunityPostEntity,
    onLikeToggle: () -> Unit,
    onAddComment: (String) -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    var showCommentOverlay by remember { mutableStateOf(false) }

    // Heart scale animation on like toggle
    val heartScale by animateFloatAsState(
        targetValue = if (post.isLikedByMe) 1.35f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "heartScale"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header (Clickable Facebook Style Profile Access)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenProfile() }
                        .padding(end = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rider_avatar_1785437464733),
                        contentDescription = post.authorName,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = "Verified Rider",
                                tint = BikerOrangePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${post.timeAgo} • ${post.bikeTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• প্রোফাইল ও চ্যাট 💬",
                                style = MaterialTheme.typography.labelSmall,
                                color = BikerOrangePrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (post.category) {
                        "Hazard Alert" -> BikerDangerRed.copy(alpha = 0.2f)
                        "Meetup" -> BikerAmberSecondary.copy(alpha = 0.2f)
                        else -> BikerOrangePrimary.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = post.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = when (post.category) {
                            "Hazard Alert" -> BikerDangerRed
                            "Meetup" -> BikerAmberSecondary
                            else -> BikerOrangePrimary
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Content
            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (post.postImageDrawable != null) {
                Spacer(modifier = Modifier.height(12.dp))
                if (post.postImageDrawable.startsWith("http://") || post.postImageDrawable.startsWith("https://")) {
                    AsyncImage(
                        model = post.postImageDrawable,
                        contentDescription = "Post image powered by Coil",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    val imageRes = when (post.postImageDrawable) {
                        "img_garage_bike_1785437451600" -> R.drawable.img_garage_bike_1785437451600
                        "img_app_icon_1785437425405" -> R.drawable.img_app_icon_1785437425405
                        else -> R.drawable.img_hero_biker_1785437438109
                    }
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "Post image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onLikeToggle,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (post.isLikedByMe) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (post.isLikedByMe) BikerDangerRed else Color.Gray,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(heartScale)
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${post.likesCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    IconButton(
                        onClick = { showCommentOverlay = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comment",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${post.commentsCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                IconButton(
                    onClick = { showCommentOverlay = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showCommentOverlay) {
        CommentSectionOverlay(
            post = post,
            onDismiss = { showCommentOverlay = false },
            onSendComment = { newComment ->
                onAddComment(newComment)
            }
        )
    }
}

data class PostComment(
    val id: Int,
    val author: String,
    val text: String,
    val time: String,
    val likes: Int = 0,
    val isLiked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSectionOverlay(
    post: CommunityPostEntity,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var commentsList by remember {
        mutableStateOf(
            listOf(
                PostComment(1, "Tanvir Ahmed 🏍️", "Great ride location! Was the road clear near the flyover?", "10m ago", 2, true),
                PostComment(2, "Shakil Hossain", "Awesome bike setup bro! Safe riding always. 🔥", "5m ago", 1, false)
            )
        )
    }
    var newCommentInput by remember { mutableStateOf("") }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Comments • মন্তব্যসমূহ (${commentsList.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Post by ${post.authorName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(color = Color.Gray.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))

                // Comments List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(commentsList, key = { it.id }) { c ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = BikerOrangePrimary,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = c.author.take(1),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(c.author, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text(c.time, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(c.text, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                }

                                IconButton(
                                    onClick = {
                                        commentsList = commentsList.map {
                                            if (it.id == c.id) it.copy(isLiked = !it.isLiked, likes = if (!it.isLiked) it.likes + 1 else it.likes - 1)
                                            else it
                                        }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        if (c.isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like Comment",
                                        tint = if (c.isLiked) BikerDangerRed else Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input Bar for new comment
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCommentInput,
                        onValueChange = { newCommentInput = it },
                        placeholder = { Text("Write a comment / মন্তব্য লিখুন...", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                            focusedBorderColor = BikerOrangePrimary
                        ),
                        trailingIcon = {
                            if (newCommentInput.isNotBlank()) {
                                IconButton(onClick = {
                                    val newC = PostComment(
                                        id = commentsList.size + 1,
                                        author = "Rashedul Islam (Me) 🏍️",
                                        text = newCommentInput,
                                        time = "Just now"
                                    )
                                    commentsList = commentsList + newC
                                    onSendComment(newCommentInput)
                                    newCommentInput = ""
                                }) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = BikerOrangePrimary)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
