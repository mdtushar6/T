package com.example.data

import kotlinx.coroutines.flow.Flow

class RideHubRepository(private val db: AppDatabase) {

    val profileFlow: Flow<RiderProfileEntity?> = db.riderDao().getProfile()
    val bikesFlow: Flow<List<BikeEntity>> = db.garageDao().getAllBikes()
    val toursFlow: Flow<List<TourPlanEntity>> = db.tourDao().getAllTours()
    val postsFlow: Flow<List<CommunityPostEntity>> = db.socialDao().getAllPosts()
    val marketplaceFlow: Flow<List<MarketplaceItemEntity>> = db.marketplaceDao().getAllMarketplaceItems()
    val emergencyContactsFlow: Flow<List<EmergencyContactEntity>> = db.emergencyDao().getEmergencyContacts()
    val nearbyRidersFlow: Flow<List<NearbyRiderEntity>> = db.nearbyRidersDao().getNearbyRiders()

    fun getMessagesWithRider(riderName: String): Flow<List<ChatMessageEntity>> =
        db.chatDao().getMessagesWithRider(riderName)

    suspend fun sendChatMessage(message: ChatMessageEntity) {
        db.chatDao().insertMessage(message)
    }

    fun getServicesForBike(bikeId: Int): Flow<List<ServiceRecordEntity>> =
        db.maintenanceDao().getServicesForBike(bikeId)

    fun getFuelRecordsForBike(bikeId: Int): Flow<List<FuelRecordEntity>> =
        db.maintenanceDao().getFuelRecordsForBike(bikeId)

    suspend fun saveProfile(profile: RiderProfileEntity) {
        db.riderDao().insertOrUpdateProfile(profile)
    }

    suspend fun addRewards(xp: Int, coins: Int) {
        db.riderDao().addRewards(xp, coins)
    }

    suspend fun addBike(bike: BikeEntity) {
        db.garageDao().insertBike(bike)
    }

    suspend fun updateOdometer(bikeId: Int, newKm: Int) {
        db.garageDao().updateOdometer(bikeId, newKm)
    }

    suspend fun addTour(tour: TourPlanEntity) {
        db.tourDao().insertTour(tour)
    }

    suspend fun toggleTourJoin(tourId: Int, currentJoined: Boolean) {
        db.tourDao().toggleTourJoin(tourId, !currentJoined)
    }

    suspend fun addServiceRecord(record: ServiceRecordEntity) {
        db.maintenanceDao().insertService(record)
    }

    suspend fun addFuelRecord(record: FuelRecordEntity) {
        db.maintenanceDao().insertFuelRecord(record)
    }

    suspend fun addPost(post: CommunityPostEntity) {
        db.socialDao().insertPost(post)
    }

    suspend fun toggleLike(postId: Int, currentLiked: Boolean) {
        db.socialDao().toggleLike(postId, !currentLiked)
    }

    suspend fun incrementCommentCount(postId: Int) {
        db.socialDao().incrementCommentCount(postId)
    }

    suspend fun addMarketplaceItem(item: MarketplaceItemEntity) {
        db.marketplaceDao().insertMarketplaceItem(item)
    }

    suspend fun addEmergencyContact(contact: EmergencyContactEntity) {
        db.emergencyDao().insertContact(contact)
    }
}
