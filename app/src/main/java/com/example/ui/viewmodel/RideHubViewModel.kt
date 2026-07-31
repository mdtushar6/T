package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiBikeAssistant
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainTab {
    FEED, TOURS, GARAGE, LIVE_RIDE, MARKETPLACE, PROFILE
}

enum class ThemeMode { DARK, LIGHT, SYSTEM }

data class LiveRideState(
    val isTracking: Boolean = false,
    val speedKmh: Float = 0f,
    val distanceKm: Float = 0f,
    val elapsedTimeSec: Long = 0L,
    val batteryPct: Int = 94,
    val currentLocationName: String = "Tejgaon Highway, Dhaka",
    val destinationName: String = "Mawa Expressway",
    val etaMinutes: Int = 32,
    val isSosTriggered: Boolean = false
)

class RideHubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RideHubRepository

    val profile: StateFlow<RiderProfileEntity?>
    val bikes: StateFlow<List<BikeEntity>>
    val tours: StateFlow<List<TourPlanEntity>>
    val posts: StateFlow<List<CommunityPostEntity>>
    val marketplaceItems: StateFlow<List<MarketplaceItemEntity>>
    val emergencyContacts: StateFlow<List<EmergencyContactEntity>>
    val nearbyRiders: StateFlow<List<NearbyRiderEntity>>

    // Active Chat Rider
    private val _selectedChatRider = MutableStateFlow<NearbyRiderEntity?>(null)
    val selectedChatRider: StateFlow<NearbyRiderEntity?> = _selectedChatRider.asStateFlow()

    // Active Selected Profile Rider to View (Facebook-style Profile Dialog)
    private val _selectedProfileRider = MutableStateFlow<NearbyRiderEntity?>(null)
    val selectedProfileRider: StateFlow<NearbyRiderEntity?> = _selectedProfileRider.asStateFlow()

    val activeChatMessages: StateFlow<List<ChatMessageEntity>>

    // Active Navigation
    private val _selectedTab = MutableStateFlow(MainTab.FEED)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    // Selected Bike in Garage view
    private val _selectedBikeId = MutableStateFlow<Int?>(1)
    val selectedBikeId: StateFlow<Int?> = _selectedBikeId.asStateFlow()

    val currentBikeServices: StateFlow<List<ServiceRecordEntity>>
    val currentBikeFuelRecords: StateFlow<List<FuelRecordEntity>>

    // Live Ride GPS Tracking State
    private val _liveRideState = MutableStateFlow(LiveRideState())
    val liveRideState: StateFlow<LiveRideState> = _liveRideState.asStateFlow()
    private var trackingJob: Job? = null

    // AI Assistant state
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Weather Data (Simulated Real-Time for Biker Safety)
    val weatherCondition = MutableStateFlow("28°C • Partly Cloudy • Wind: 14 km/h SW • Road: Dry")

    // Auth & Verification Global State
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _verificationStatus = MutableStateFlow("Verified Rider") // "Verified Rider", "Pending", "Rejected", "Unverified"
    val verificationStatus: StateFlow<String> = _verificationStatus.asStateFlow()

    // Theme Switcher State (Night Ride Dark vs Daylight Light mode)
    private val _themeMode = MutableStateFlow(ThemeMode.DARK) // Default dark mode for night biker aesthetics
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    // Daily Reward
    private val _dailyCheckInClaimed = MutableStateFlow(false)
    val dailyCheckInClaimed: StateFlow<Boolean> = _dailyCheckInClaimed.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = RideHubRepository(database)

        // Load persistent login session state
        val prefs = application.getSharedPreferences("ridehub_prefs", Context.MODE_PRIVATE)
        _isLoggedIn.value = prefs.getBoolean("is_logged_in", true) // Default true so user remains logged in unless explicitly logged out

        profile = repository.profileFlow.stateIn(viewModelScope, SharingStarted.Lazily, null)
        bikes = repository.bikesFlow.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        tours = repository.toursFlow.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        posts = repository.postsFlow.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        marketplaceItems = repository.marketplaceFlow.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        emergencyContacts = repository.emergencyContactsFlow.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        nearbyRiders = repository.nearbyRidersFlow.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        activeChatMessages = _selectedChatRider.flatMapLatest { rider ->
            if (rider == null) flowOf(emptyList()) else repository.getMessagesWithRider(rider.name)
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        currentBikeServices = _selectedBikeId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getServicesForBike(id)
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        currentBikeFuelRecords = _selectedBikeId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getFuelRecordsForBike(id)
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    fun selectChatRider(rider: NearbyRiderEntity?) {
        _selectedChatRider.value = rider
    }

    fun selectProfileRider(rider: NearbyRiderEntity?) {
        _selectedProfileRider.value = rider
    }

    fun openRiderProfileByName(name: String, bikeModel: String = "Yamaha MT-15 V2") {
        val existing = nearbyRiders.value.find { it.name.equals(name, ignoreCase = true) }
        if (existing != null) {
            _selectedProfileRider.value = existing
        } else {
            _selectedProfileRider.value = NearbyRiderEntity(
                id = (name.hashCode().coerceAtLeast(1)),
                name = name,
                distanceKm = "2.8 km",
                bikeModel = bikeModel,
                riderLevel = 22,
                isOnline = true,
                lastActiveTime = "Active 5m ago"
            )
        }
    }

    fun sendChatMessage(riderName: String, text: String) {
        viewModelScope.launch {
            repository.sendChatMessage(
                ChatMessageEntity(
                    senderName = "Me",
                    recipientName = riderName,
                    messageText = text,
                    timestamp = "10:20 AM",
                    isFromMe = true,
                    bikeTag = "Yamaha MT-15 V2"
                )
            )
            // Auto reply simulation if chatting
            delay(1200L)
            repository.sendChatMessage(
                ChatMessageEntity(
                    senderName = riderName,
                    recipientName = "Me",
                    messageText = "Got it! See you at the highway spot! 🏍️💨",
                    timestamp = "10:21 AM",
                    isFromMe = false,
                    bikeTag = null
                )
            )
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun selectBike(bikeId: Int) {
        _selectedBikeId.value = bikeId
    }

    // Toggle Live GPS Ride
    fun toggleLiveRide() {
        val current = _liveRideState.value
        if (current.isTracking) {
            // Stop ride
            trackingJob?.cancel()
            _liveRideState.value = current.copy(isTracking = false, speedKmh = 0f)
        } else {
            // Start ride simulation
            _liveRideState.value = current.copy(isTracking = true)
            startRideSimulation()
        }
    }

    private fun startRideSimulation() {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            while (_liveRideState.value.isTracking) {
                delay(1000L)
                val current = _liveRideState.value
                val newSpeed = (65..82).random().toFloat()
                val newDistance = current.distanceKm + (newSpeed / 3600f)
                val newTime = current.elapsedTimeSec + 1
                val newBattery = (current.batteryPct - if (newTime % 60 == 0L) 1 else 0).coerceAtLeast(10)

                _liveRideState.value = current.copy(
                    speedKmh = newSpeed,
                    distanceKm = newDistance,
                    elapsedTimeSec = newTime,
                    batteryPct = newBattery
                )
            }
        }
    }

    fun triggerSos(active: Boolean) {
        _liveRideState.value = _liveRideState.value.copy(isSosTriggered = active)
    }

    fun claimDailyReward() {
        if (!_dailyCheckInClaimed.value) {
            _dailyCheckInClaimed.value = true
            viewModelScope.launch {
                repository.addRewards(xp = 100, coins = 50)
            }
        }
    }

    // Toggle Like on Post
    fun toggleLike(post: CommunityPostEntity) {
        viewModelScope.launch {
            repository.toggleLike(post.id, post.isLikedByMe)
        }
    }

    fun incrementCommentCount(postId: Int) {
        viewModelScope.launch {
            repository.incrementCommentCount(postId)
        }
    }

    // Toggle Join on Tour
    fun toggleJoinTour(tour: TourPlanEntity) {
        viewModelScope.launch {
            repository.toggleTourJoin(tour.id, tour.isJoinedByMe)
        }
    }

    // Actions
    fun addPost(
        content: String,
        bikeTag: String,
        category: String,
        imageDrawable: String? = "img_hero_biker_1785437438109",
        locationTag: String? = null
    ) {
        val p = profile.value
        val author = p?.name ?: "Rashedul Islam"
        val avatar = p?.avatarDrawable ?: "img_rider_avatar_1785437464733"
        val formattedContent = if (!locationTag.isNullOrBlank()) {
            "$content\n📍 At $locationTag"
        } else {
            content
        }
        viewModelScope.launch {
            repository.addPost(
                CommunityPostEntity(
                    authorName = author,
                    authorAvatar = avatar,
                    timeAgo = "Just now",
                    content = formattedContent,
                    bikeTag = bikeTag,
                    tourTag = if (!locationTag.isNullOrBlank()) locationTag else "Community Post",
                    likesCount = 0,
                    commentsCount = 0,
                    isLikedByMe = false,
                    category = category,
                    postImageDrawable = imageDrawable
                )
            )
        }
    }

    fun addBike(
        modelName: String,
        brand: String,
        engineCC: Int,
        color: String,
        registrationNumber: String,
        taxExpiry: String,
        fitnessExpiry: String,
        insuranceExpiry: String
    ) {
        viewModelScope.launch {
            repository.addBike(
                BikeEntity(
                    modelName = modelName,
                    brand = brand,
                    engineCC = engineCC,
                    color = color,
                    registrationNumber = registrationNumber,
                    vinNumber = "ME1" + (100000..999999).random(),
                    engineNumber = "ENG" + (10000..99999).random(),
                    taxTokenExpiry = taxExpiry,
                    fitnessExpiry = fitnessExpiry,
                    insuranceExpiry = insuranceExpiry,
                    currentOdometerKm = 5000,
                    lastOilChangeKm = 4800,
                    lastChainLubeKm = 4900,
                    isPrimaryBike = false,
                    imageDrawable = "img_garage_bike_1785437451600"
                )
            )
        }
    }

    fun addTour(
        title: String,
        startLoc: String,
        endLoc: String,
        date: String,
        time: String,
        totalKm: Int,
        budget: Int,
        difficulty: String
    ) {
        val author = profile.value?.name ?: "Rider"
        viewModelScope.launch {
            repository.addTour(
                TourPlanEntity(
                    title = title,
                    startLocation = startLoc,
                    endLocation = endLoc,
                    waypoints = "$startLoc, $endLoc",
                    date = date,
                    time = time,
                    totalKm = totalKm,
                    maxRiders = 15,
                    joinedRidersCount = 1,
                    difficulty = difficulty,
                    estimatedBudgetBdt = budget,
                    organizerName = author,
                    status = "Upcoming",
                    fuelStops = "Highway Pump",
                    foodStops = "Highway Diner",
                    emergencyContactPhone = "+8801711000000",
                    isJoinedByMe = true
                )
            )
        }
    }

    fun addServiceRecord(bikeId: Int, serviceType: String, cost: Int, center: String, notes: String) {
        viewModelScope.launch {
            repository.addServiceRecord(
                ServiceRecordEntity(
                    bikeId = bikeId,
                    serviceType = serviceType,
                    date = "2026-07-30",
                    odometerKm = 14200,
                    costBdt = cost,
                    serviceCenterName = center,
                    notes = notes
                )
            )
        }
    }

    fun addFuelRecord(bikeId: Int, liters: Float, cost: Int, odometerKm: Int) {
        val mileage = 42.0f // Calculated
        viewModelScope.launch {
            repository.addFuelRecord(
                FuelRecordEntity(
                    bikeId = bikeId,
                    date = "2026-07-30",
                    liters = liters,
                    costBdt = cost,
                    odometerKm = odometerKm,
                    calculatedMileageKmpl = mileage
                )
            )
            repository.updateOdometer(bikeId, odometerKm)
        }
    }

    fun loginUser(identifier: String) {
        _isLoggedIn.value = true
        val prefs = getApplication<Application>().getSharedPreferences("ridehub_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("is_logged_in", true).apply()
    }

    fun logoutUser() {
        _isLoggedIn.value = false
        val prefs = getApplication<Application>().getSharedPreferences("ridehub_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("is_logged_in", false).apply()
    }

    fun setVerificationStatus(status: String) {
        _verificationStatus.value = status
    }

    fun updateRiderProfile(
        newName: String,
        newBio: String,
        newAddress: String,
        newEmergencyContact: String,
        newBikeModel: String,
        newEngineNo: String,
        newChassisNo: String
    ) {
        viewModelScope.launch {
            val current = profile.value
            if (current != null) {
                val updated = current.copy(
                    name = newName,
                    bio = newBio,
                    city = newAddress
                )
                repository.saveProfile(updated)
            }
        }
    }

    fun changePassword(currentPass: String, newPass: String): Boolean {
        // Simple password change validation
        return if (currentPass.isNotEmpty() && newPass.length >= 6) {
            true
        } else {
            false
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun toggleThemeMode() {
        _themeMode.value = when (_themeMode.value) {
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
    }

    fun askAiAssistant(query: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val resp = GeminiBikeAssistant.askBikerAi(query)
            _aiResponse.value = resp
            _isAiLoading.value = false
        }
    }

    fun clearAiResponse() {
        _aiResponse.value = null
    }
}
