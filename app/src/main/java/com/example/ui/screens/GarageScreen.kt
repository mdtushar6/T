package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BikeEntity
import com.example.data.FuelRecordEntity
import com.example.data.ServiceRecordEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageScreen(
    viewModel: RideHubViewModel,
    onOpenAddBike: () -> Unit,
    onOpenAddService: () -> Unit,
    onOpenAddFuel: () -> Unit
) {
    val bikes by viewModel.bikes.collectAsState()
    val selectedBikeId by viewModel.selectedBikeId.collectAsState()
    val services by viewModel.currentBikeServices.collectAsState()
    val fuelRecords by viewModel.currentBikeFuelRecords.collectAsState()

    val selectedBike = remember(bikes, selectedBikeId) {
        bikes.find { it.id == selectedBikeId } ?: bikes.firstOrNull()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "My Bike Garage & Vault",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Maintenance, Vault & Mileage Tracker",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerOrangePrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAddBike) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Bike",
                            tint = BikerOrangePrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
            // Bike Switcher Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bikes, key = { it.id }) { bike ->
                        val isSelected = (bike.id == selectedBike?.id)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) BikerOrangePrimary else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .width(180.dp)
                                .clickable { viewModel.selectBike(bike.id) }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = bike.brand.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bike.modelName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${bike.engineCC} CC • ${bike.color}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            if (selectedBike != null) {
                // Bike Showcase Hero Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_garage_bike_1785437451600),
                                    contentDescription = selectedBike.modelName,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Surface(
                                    shape = RoundedCornerShape(bottomEnd = 12.dp),
                                    color = BikerOrangePrimary,
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = selectedBike.registrationNumber,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = selectedBike.modelName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "VIN: ${selectedBike.vinNumber} | Engine: ${selectedBike.engineNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    BadgePill(text = "GPS Active", color = BikerNeonGreen)
                                    BadgePill(text = if (selectedBike.isPpfCoated) "PPF Coated" else "No PPF", color = BikerAmberSecondary)
                                    BadgePill(text = if (selectedBike.isCeramicCoated) "Ceramic 9H" else "Standard", color = Color.LightGray)
                                }
                            }
                        }
                    }
                }

                // Service & Maintenance Health Indicators
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Maintenance Reminders",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = onOpenAddService,
                                    colors = ButtonDefaults.buttonColors(containerColor = BikerOrangePrimary)
                                ) {
                                    Text("Log Service")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Engine Oil Progress
                            val kmSinceOil = selectedBike.currentOdometerKm - selectedBike.lastOilChangeKm
                            val oilProgress = (kmSinceOil.toFloat() / selectedBike.oilChangeIntervalKm).coerceIn(0f, 1f)
                            MaintenanceProgressItem(
                                title = "Engine Oil",
                                currentKm = kmSinceOil,
                                intervalKm = selectedBike.oilChangeIntervalKm,
                                progress = oilProgress,
                                warning = oilProgress >= 0.85f
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Chain Lube Progress
                            val kmSinceChain = selectedBike.currentOdometerKm - selectedBike.lastChainLubeKm
                            val chainProgress = (kmSinceChain.toFloat() / selectedBike.chainLubeIntervalKm).coerceIn(0f, 1f)
                            MaintenanceProgressItem(
                                title = "Chain Cleaning & Lube",
                                currentKm = kmSinceChain,
                                intervalKm = selectedBike.chainLubeIntervalKm,
                                progress = chainProgress,
                                warning = chainProgress >= 0.8f
                            )
                        }
                    }
                }

                // Bike Documents Digital Vault
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Digital Documents Vault",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            DocumentExpiryRow(title = "Tax Token", expiryDate = selectedBike.taxTokenExpiry, status = "Valid")
                            Spacer(modifier = Modifier.height(8.dp))
                            DocumentExpiryRow(title = "Fitness Certificate", expiryDate = selectedBike.fitnessExpiry, status = "Valid")
                            Spacer(modifier = Modifier.height(8.dp))
                            DocumentExpiryRow(title = "Insurance Policy", expiryDate = selectedBike.insuranceExpiry, status = "Valid")
                        }
                    }
                }

                // Fuel & Mileage Tracker
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Fuel & Mileage Tracker",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Avg: 43.5 km/L • Cost: ~৳ 2.8/km",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BikerAmberSecondary
                                    )
                                }
                                Button(
                                    onClick = onOpenAddFuel,
                                    colors = ButtonDefaults.buttonColors(containerColor = BikerAmberSecondary, contentColor = Color.Black)
                                ) {
                                    Text("Log Fuel")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (fuelRecords.isEmpty()) {
                                Text(
                                    text = "No fuel logs yet. Tap Log Fuel to track mileage.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            } else {
                                fuelRecords.forEach { fuel ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${fuel.date} • ${fuel.liters}L",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "৳ ${fuel.costBdt} BDT (${fuel.calculatedMileageKmpl} km/L)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent Service History List
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Service History",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            if (services.isEmpty()) {
                                Text(
                                    text = "No service logs available.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            } else {
                                services.forEach { service ->
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = service.serviceType,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "৳ ${service.costBdt} BDT",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = BikerOrangePrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "${service.date} @ ${service.odometerKm} km • ${service.serviceCenterName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.Gray.copy(alpha = 0.2f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgePill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MaintenanceProgressItem(
    title: String,
    currentKm: Int,
    intervalKm: Int,
    progress: Float,
    warning: Boolean
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$currentKm / $intervalKm km",
                style = MaterialTheme.typography.labelSmall,
                color = if (warning) BikerDangerRed else Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (warning) BikerDangerRed else BikerOrangePrimary,
            trackColor = DarkSurfaceVariant
        )
    }
}

@Composable
fun DocumentExpiryRow(title: String, expiryDate: String, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.VerifiedUser,
                contentDescription = title,
                tint = BikerNeonGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }

        Text(
            text = "Expires: $expiryDate",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}
