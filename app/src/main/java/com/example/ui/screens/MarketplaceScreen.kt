package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.R
import com.example.data.MarketplaceItemEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.RideHubViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: RideHubViewModel,
    onOpenAddListing: () -> Unit
) {
    val items by viewModel.marketplaceItems.collectAsState()
    var selectedCat by remember { mutableStateOf("All") }
    val categories = listOf("All", "Motorcycles", "Helmets", "Jackets", "Gloves", "Accessories")

    val filteredItems = remember(items, selectedCat) {
        if (selectedCat == "All") items else items.filter { it.category == selectedCat }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Rider Marketplace & Gear",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Buy & Sell Bikes, Helmets & Armor",
                            style = MaterialTheme.typography.labelSmall,
                            color = BikerOrangePrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAddListing) {
                        Icon(Icons.Default.AddBusiness, contentDescription = "Sell Gear", tint = BikerOrangePrimary)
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
            // Category Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = (selectedCat == cat),
                            onClick = { selectedCat = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BikerOrangePrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Items List
            items(filteredItems, key = { it.id }) { item ->
                MarketplaceCard(item = item)
            }
        }
    }
}

@Composable
fun MarketplaceCard(item: MarketplaceItemEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Image(
                painter = painterResource(
                    id = if (item.category == "Helmets") R.drawable.img_garage_bike_1785437451600 else R.drawable.img_hero_biker_1785437438109
                ),
                contentDescription = item.title,
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BikerAmberSecondary.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${item.category} • ${item.condition}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BikerAmberSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )

                Text(
                    text = "৳ ${item.priceBdt} BDT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BikerOrangePrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📍 ${item.location}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )

                    IconButton(
                        onClick = {},
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = "Call Seller", tint = BikerOrangePrimary)
                    }
                }
            }
        }
    }
}
