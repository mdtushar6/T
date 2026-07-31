package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.screens.*
import com.example.ui.theme.BikerOrangePrimary
import com.example.ui.theme.RideHubTheme
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.RideHubViewModel
import com.example.ui.viewmodel.ThemeMode

class MainActivity : ComponentActivity() {

    private val viewModel: RideHubViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val isDarkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            RideHubTheme(darkTheme = isDarkTheme) {
                val selectedTab by viewModel.selectedTab.collectAsState()
                val isLoggedIn by viewModel.isLoggedIn.collectAsState()

                var showAiDialog by remember { mutableStateOf(false) }
                var showSosDialog by remember { mutableStateOf(false) }
                var showCreatePostDialog by remember { mutableStateOf(false) }
                var showCreateTourDialog by remember { mutableStateOf(false) }
                var showAddBikeDialog by remember { mutableStateOf(false) }
                var showAddServiceDialog by remember { mutableStateOf(false) }
                var showAddFuelDialog by remember { mutableStateOf(false) }
                var showAuthDialog by remember { mutableStateOf(false) }
                var initialAuthMode by remember { mutableStateOf(AuthMode.LOGIN) }

                val selectedBikeId by viewModel.selectedBikeId.collectAsState()
                val selectedChatRider by viewModel.selectedChatRider.collectAsState()
                val selectedProfileRider by viewModel.selectedProfileRider.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavigationBarItem(
                                selected = (selectedTab == MainTab.FEED),
                                onClick = { viewModel.selectTab(MainTab.FEED) },
                                icon = {
                                    Icon(
                                        if (selectedTab == MainTab.FEED) Icons.Default.DynamicFeed else Icons.Outlined.DynamicFeed,
                                        contentDescription = "Feed"
                                    )
                                },
                                label = { Text("Feed") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BikerOrangePrimary,
                                    selectedTextColor = BikerOrangePrimary,
                                    indicatorColor = BikerOrangePrimary.copy(alpha = 0.15f)
                                )
                            )

                            NavigationBarItem(
                                selected = (selectedTab == MainTab.TOURS),
                                onClick = { viewModel.selectTab(MainTab.TOURS) },
                                icon = {
                                    Icon(
                                        if (selectedTab == MainTab.TOURS) Icons.Default.Explore else Icons.Outlined.Explore,
                                        contentDescription = "Tours"
                                    )
                                },
                                label = { Text("Tours") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BikerOrangePrimary,
                                    selectedTextColor = BikerOrangePrimary,
                                    indicatorColor = BikerOrangePrimary.copy(alpha = 0.15f)
                                )
                            )

                            NavigationBarItem(
                                selected = (selectedTab == MainTab.LIVE_RIDE),
                                onClick = { viewModel.selectTab(MainTab.LIVE_RIDE) },
                                icon = {
                                    Icon(
                                        if (selectedTab == MainTab.LIVE_RIDE) Icons.Default.Navigation else Icons.Outlined.Navigation,
                                        contentDescription = "Live GPS"
                                    )
                                },
                                label = { Text("Live Ride") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BikerOrangePrimary,
                                    selectedTextColor = BikerOrangePrimary,
                                    indicatorColor = BikerOrangePrimary.copy(alpha = 0.15f)
                                )
                            )

                            NavigationBarItem(
                                selected = (selectedTab == MainTab.GARAGE),
                                onClick = { viewModel.selectTab(MainTab.GARAGE) },
                                icon = {
                                    Icon(
                                        if (selectedTab == MainTab.GARAGE) Icons.Default.TwoWheeler else Icons.Outlined.TwoWheeler,
                                        contentDescription = "Garage"
                                    )
                                },
                                label = { Text("Garage") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BikerOrangePrimary,
                                    selectedTextColor = BikerOrangePrimary,
                                    indicatorColor = BikerOrangePrimary.copy(alpha = 0.15f)
                                )
                            )

                            NavigationBarItem(
                                selected = (selectedTab == MainTab.PROFILE),
                                onClick = { viewModel.selectTab(MainTab.PROFILE) },
                                icon = {
                                    Icon(
                                        if (selectedTab == MainTab.PROFILE) Icons.Default.Person else Icons.Outlined.Person,
                                        contentDescription = "Profile"
                                    )
                                },
                                label = { Text("Profile") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BikerOrangePrimary,
                                    selectedTextColor = BikerOrangePrimary,
                                    indicatorColor = BikerOrangePrimary.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (selectedTab) {
                            MainTab.FEED -> HomeFeedScreen(
                                viewModel = viewModel,
                                onOpenAiAssistant = { showAiDialog = true },
                                onOpenSos = { showSosDialog = true },
                                onOpenCreatePost = { showCreatePostDialog = true }
                            )
                            MainTab.TOURS -> ToursScreen(
                                viewModel = viewModel,
                                onOpenCreateTour = { showCreateTourDialog = true },
                                onAskAiTourPlanner = { showAiDialog = true },
                                onStartRouteTracking = { start, end ->
                                    viewModel.selectTab(MainTab.LIVE_RIDE)
                                    if (!viewModel.liveRideState.value.isTracking) {
                                        viewModel.toggleLiveRide()
                                    }
                                }
                            )
                            MainTab.LIVE_RIDE -> LiveRideScreen(
                                viewModel = viewModel,
                                onOpenSos = { showSosDialog = true }
                            )
                            MainTab.GARAGE -> GarageScreen(
                                viewModel = viewModel,
                                onOpenAddBike = { showAddBikeDialog = true },
                                onOpenAddService = { showAddServiceDialog = true },
                                onOpenAddFuel = { showAddFuelDialog = true }
                            )
                            MainTab.MARKETPLACE -> MarketplaceScreen(
                                viewModel = viewModel,
                                onOpenAddListing = { showCreatePostDialog = true }
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                viewModel = viewModel,
                                onOpenSos = { showSosDialog = true },
                                onOpenAuth = { mode ->
                                    initialAuthMode = mode
                                    showAuthDialog = true
                                }
                            )
                        }
                    }

                    if (!isLoggedIn) {
                        AuthAndVerificationDialog(
                            viewModel = viewModel,
                            initialMode = AuthMode.LOGIN,
                            onDismiss = {} // Mandatory login on fresh app launch / logout
                        )
                    } else if (showAuthDialog) {
                        AuthAndVerificationDialog(
                            viewModel = viewModel,
                            initialMode = initialAuthMode,
                            onDismiss = { showAuthDialog = false }
                        )
                    }

                    // Dialog Controllers
                    if (showAiDialog) {
                        AiAssistantDialog(
                            viewModel = viewModel,
                            onDismiss = { showAiDialog = false }
                        )
                    }

                    if (showSosDialog) {
                        SosEmergencyDialog(
                            viewModel = viewModel,
                            onDismiss = { showSosDialog = false }
                        )
                    }

                    if (showCreatePostDialog) {
                        CreatePostDialog(
                            viewModel = viewModel,
                            onDismiss = { showCreatePostDialog = false }
                        )
                    }

                    if (showCreateTourDialog) {
                        CreateTourDialog(
                            viewModel = viewModel,
                            onDismiss = { showCreateTourDialog = false }
                        )
                    }

                    if (showAddBikeDialog) {
                        AddBikeDialog(
                            viewModel = viewModel,
                            onDismiss = { showAddBikeDialog = false }
                        )
                    }

                    if (showAddServiceDialog && selectedBikeId != null) {
                        AddServiceDialog(
                            bikeId = selectedBikeId!!,
                            viewModel = viewModel,
                            onDismiss = { showAddServiceDialog = false }
                        )
                    }

                    if (showAddFuelDialog && selectedBikeId != null) {
                        AddFuelDialog(
                            bikeId = selectedBikeId!!,
                            viewModel = viewModel,
                            onDismiss = { showAddFuelDialog = false }
                        )
                    }

                    if (selectedProfileRider != null) {
                        RiderProfileDialog(
                            rider = selectedProfileRider!!,
                            viewModel = viewModel,
                            onDismiss = { viewModel.selectProfileRider(null) },
                            onOpenChat = { rider ->
                                viewModel.selectChatRider(rider)
                            }
                        )
                    }

                    if (selectedChatRider != null) {
                        RiderChatDialog(
                            rider = selectedChatRider!!,
                            viewModel = viewModel,
                            onDismiss = { viewModel.selectChatRider(null) }
                        )
                    }
                }
            }
        }
    }
}
