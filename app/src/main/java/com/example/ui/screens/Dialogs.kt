package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantDialog(
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    val aiResponse by viewModel.aiResponse.collectAsState()
    val isLoading by viewModel.isAiLoading.collectAsState()
    var queryText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = BikerAmberSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("BikerVerse AI Assistant", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ask anything about highway tour routes, bike maintenance, oil suggestions, or fuel economy optimization.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    placeholder = { Text("e.g. Plan a 1-day tour from Dhaka to Sylhet") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3
                )

                Button(
                    onClick = {
                        if (queryText.isNotBlank()) {
                            viewModel.askAiAssistant(queryText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary),
                    enabled = !isLoading && queryText.isNotBlank()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text("Ask AI Assistant")
                    }
                }

                if (aiResponse != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiResponse!!,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                viewModel.clearAiResponse()
                onDismiss()
            }) {
                Text("Close")
            }
        }
    )
}

@Composable
fun SosEmergencyDialog(
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Emergency, contentDescription = "SOS", tint = BikerDangerRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Emergency SOS & Assistance", fontWeight = FontWeight.Bold, color = BikerDangerRed)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BikerDangerRed.copy(alpha = 0.15f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "🚨 Highway Emergency Trigger",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BikerDangerRed
                        )
                        Text(
                            text = "Broadcast live GPS coordinates to family contacts & national emergency hotline.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Button(
                    onClick = { viewModel.triggerSos(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = BikerDangerRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = "Call 999")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call National Emergency Hotline (999)")
                }

                Text("Nearby Emergency Facilities", fontWeight = FontWeight.Bold)

                Text("🏥 Square Hospital Highway Emergency Unit (3.2 km)")
                Text("Police Tejgaon Highway Patrol Station (1.8 km)")
                Text("🛠️ 24/7 Mobile Bike Rescue Service (+8801700998877)")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostDialog(
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()

    var contentText by remember { mutableStateOf("") }
    var bikeTag by remember { mutableStateOf("Yamaha MT-15 V2") }
    var category by remember { mutableStateOf("Ride Story") }
    var selectedAudience by remember { mutableStateOf("Public 🌐") }
    var locationTag by remember { mutableStateOf("Tejgaon Flyover, Dhaka") }
    var feelingTag by remember { mutableStateOf("On a Highway Tour 🏍️") }
    var selectedImageDrawable by remember { mutableStateOf<String?>("img_hero_biker_1785437438109") }

    var showPhotoPicker by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }
    var showFeelingPicker by remember { mutableStateOf(false) }

    val categories = listOf("Ride Story", "Hazard Alert 🚨", "Meetup 🏁", "Question ❓", "Bike Review ⭐")
    val sampleLocations = listOf(
        "Tejgaon Flyover, Dhaka",
        "Mawa Expressway Toll Plaza",
        "Sylhet Jaflong Highway",
        "Cox's Bazar Marine Drive",
        "Padma Bridge Overlook",
        "Bhairab Highway Rest Point"
    )
    val sampleFeelings = listOf(
        "On a Highway Tour 🏍️",
        "Feeling Thrilled 🤩",
        "At Gas Station ⛽",
        "Road Hazard Caution ⚠️",
        "Modding Bike Parts 🛠️"
    )
    val samplePhotos = listOf(
        "Highway Sunrise Shot" to "img_hero_biker_1785437438109",
        "Garage Custom Modifications" to "img_garage_bike_1785437451600",
        "Biker Passport Verified Card" to "img_app_icon_1785437425405"
    )

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Facebook Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }

                    Text(
                        text = "Create Post • ফেজবুক পোস্ট",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            if (contentText.isNotBlank()) {
                                viewModel.addPost(
                                    content = if (feelingTag.isNotBlank()) "$contentText\n— $feelingTag" else contentText,
                                    bikeTag = bikeTag,
                                    category = category.replace(" 🚨", "").replace(" 🏁", "").replace(" ❓", "").replace(" ⭐", ""),
                                    imageDrawable = selectedImageDrawable,
                                    locationTag = locationTag
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = contentText.isNotBlank()
                    ) {
                        Text("POST", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Divider(color = Color.Gray.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // User Identity & Privacy Row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = BikerOrangePrimary,
                            modifier = Modifier.size(48.dp)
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

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = profile?.name ?: "Rashedul Islam",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DarkSurfaceVariant,
                                    modifier = Modifier.clickable {
                                        selectedAudience = if (selectedAudience.contains("Public")) "Bikers Only 🏍️" else "Public 🌐"
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(selectedAudience, fontSize = 11.sp, color = Color.Gray)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BikerAmberSecondary.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "+10 XP Post Bonus",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BikerAmberSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Category Selection Chips
                    Text("Select Post Type", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = (category == cat),
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BikerOrangePrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Rich Text Input
                    OutlinedTextField(
                        value = contentText,
                        onValueChange = { contentText = it },
                        placeholder = { Text("What's on your mind? Share ride story, road alert, or bike review... (আপনার মনে কি আছে?)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                            focusedBorderColor = BikerOrangePrimary
                        )
                    )

                    // Attached Feeling / Location Preview Tags
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (locationTag.isNotBlank()) {
                            AssistChip(
                                onClick = { showLocationPicker = true },
                                label = { Text("📍 $locationTag", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = BikerOrangePrimary, modifier = Modifier.size(14.dp)) }
                            )
                        }
                        if (feelingTag.isNotBlank()) {
                            AssistChip(
                                onClick = { showFeelingPicker = true },
                                label = { Text(feelingTag, fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.SentimentSatisfiedAlt, contentDescription = null, tint = BikerAmberSecondary, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }

                    // Attached Photo Preview Box
                    if (selectedImageDrawable != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkSurfaceVariant)
                        ) {
                            val resId = when (selectedImageDrawable) {
                                "img_garage_bike_1785437451600" -> R.drawable.img_garage_bike_1785437451600
                                "img_app_icon_1785437425405" -> R.drawable.img_app_icon_1785437425405
                                else -> R.drawable.img_hero_biker_1785437438109
                            }
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = "Attached Photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            IconButton(
                                onClick = { selectedImageDrawable = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    .size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove Photo", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Bike Tag Input
                    OutlinedTextField(
                        value = bikeTag,
                        onValueChange = { bikeTag = it },
                        label = { Text("Bike Model Tag (e.g. Yamaha MT-15)") },
                        leadingIcon = { Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = BikerOrangePrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Facebook Style "Add to Your Post" Toolbar
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ADD TO YOUR POST • ছবিতে আপলোড করুন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Photo Upload Action
                            IconButton(onClick = { showPhotoPicker = true }) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = "Photo", tint = BikerNeonGreen)
                            }

                            // Tag Location
                            IconButton(onClick = { showLocationPicker = true }) {
                                Icon(Icons.Default.AddLocationAlt, contentDescription = "Location", tint = BikerOrangePrimary)
                            }

                            // Feeling / Activity
                            IconButton(onClick = { showFeelingPicker = true }) {
                                Icon(Icons.Default.InsertEmoticon, contentDescription = "Feeling", tint = BikerAmberSecondary)
                            }

                            // Tag Bike / Hazard
                            IconButton(onClick = { category = "Hazard Alert 🚨" }) {
                                Icon(Icons.Default.Warning, contentDescription = "Hazard Alert", tint = BikerDangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    // Photo Picker Dialog
    if (showPhotoPicker) {
        AlertDialog(
            onDismissRequest = { showPhotoPicker = false },
            title = { Text("📸 Select Photo to Upload") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    samplePhotos.forEach { (title, drawable) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedImageDrawable = drawable
                                    showPhotoPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = BikerOrangePrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(title, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhotoPicker = false }) { Text("Cancel") }
            }
        )
    }

    // Location Picker Dialog
    if (showLocationPicker) {
        AlertDialog(
            onDismissRequest = { showLocationPicker = false },
            title = { Text("📍 Check-in Location") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleLocations.forEach { loc ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    locationTag = loc
                                    showLocationPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = BikerOrangePrimary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(loc, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationPicker = false }) { Text("Cancel") }
            }
        )
    }

    // Feeling Picker Dialog
    if (showFeelingPicker) {
        AlertDialog(
            onDismissRequest = { showFeelingPicker = false },
            title = { Text("😀 Select Feeling or Ride Activity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleFeelings.forEach { feel ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    feelingTag = feel
                                    showFeelingPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.SentimentSatisfiedAlt, contentDescription = null, tint = BikerAmberSecondary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(feel, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFeelingPicker = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CreateTourDialog(
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var startLoc by remember { mutableStateOf("Dhaka") }
    var endLoc by remember { mutableStateOf("Cox's Bazar") }
    var date by remember { mutableStateOf("2026-08-20") }
    var time by remember { mutableStateOf("05:00 AM") }
    var totalKm by remember { mutableStateOf("400") }
    var budget by remember { mutableStateOf("3500") }
    var difficulty by remember { mutableStateOf("Moderate") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan New Tour", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tour Title") })
                OutlinedTextField(value = startLoc, onValueChange = { startLoc = it }, label = { Text("Start Location") })
                OutlinedTextField(value = endLoc, onValueChange = { endLoc = it }, label = { Text("End Location") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") })
                OutlinedTextField(value = totalKm, onValueChange = { totalKm = it }, label = { Text("Total Distance (KM)") })
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Estimated Budget (BDT)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addTour(
                            title = title,
                            startLoc = startLoc,
                            endLoc = endLoc,
                            date = date,
                            time = time,
                            totalKm = totalKm.toIntOrNull() ?: 200,
                            budget = budget.toIntOrNull() ?: 2000,
                            difficulty = difficulty
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
            ) { Text("Save Tour") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddBikeDialog(
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    var modelName by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var engineCC by remember { mutableStateOf("160") }
    var color by remember { mutableStateOf("Black") }
    var regNo by remember { mutableStateOf("Dhaka Metro LA-00-1122") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Bike to Garage", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = modelName, onValueChange = { modelName = it }, label = { Text("Model Name (e.g. Pulsar N250)") })
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand (e.g. Bajaj)") })
                OutlinedTextField(value = engineCC, onValueChange = { engineCC = it }, label = { Text("Engine CC") })
                OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Registration No.") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (modelName.isNotBlank()) {
                        viewModel.addBike(
                            modelName = modelName,
                            brand = brand,
                            engineCC = engineCC.toIntOrNull() ?: 150,
                            color = color,
                            registrationNumber = regNo,
                            taxExpiry = "2027-05-01",
                            fitnessExpiry = "2027-05-01",
                            insuranceExpiry = "2026-12-31"
                        )
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
            ) { Text("Add Bike") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddServiceDialog(
    bikeId: Int,
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    var serviceType by remember { mutableStateOf("Engine Oil & Filter Change") }
    var cost by remember { mutableStateOf("1200") }
    var center by remember { mutableStateOf("Tejgaon Service Center") }
    var notes by remember { mutableStateOf("Synthetic oil replaced") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Service Record", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = serviceType, onValueChange = { serviceType = it }, label = { Text("Service Type") })
                OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Cost (BDT)") })
                OutlinedTextField(value = center, onValueChange = { center = it }, label = { Text("Service Center") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.addServiceRecord(
                        bikeId = bikeId,
                        serviceType = serviceType,
                        cost = cost.toIntOrNull() ?: 500,
                        center = center,
                        notes = notes
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
            ) { Text("Save Record") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddFuelDialog(
    bikeId: Int,
    viewModel: RideHubViewModel,
    onDismiss: () -> Unit
) {
    var liters by remember { mutableStateOf("8.5") }
    var cost by remember { mutableStateOf("1100") }
    var odo by remember { mutableStateOf("14500") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Fuel Refill", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = liters, onValueChange = { liters = it }, label = { Text("Fuel Quantity (Liters)") })
                OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Total Cost (BDT)") })
                OutlinedTextField(value = odo, onValueChange = { odo = it }, label = { Text("Current Odometer (KM)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.addFuelRecord(
                        bikeId = bikeId,
                        liters = liters.toFloatOrNull() ?: 5.0f,
                        cost = cost.toIntOrNull() ?: 600,
                        odometerKm = odo.toIntOrNull() ?: 14000
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BikerAmberSecondary, contentColor = Color.Black)
            ) { Text("Save Fuel Log") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
