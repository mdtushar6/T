package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RiderDao {
    @Query("SELECT * FROM rider_profile WHERE id = 1")
    fun getProfile(): Flow<RiderProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: RiderProfileEntity)

    @Query("UPDATE rider_profile SET xpPoints = xpPoints + :addXp, coins = coins + :addCoins WHERE id = 1")
    suspend fun addRewards(addXp: Int, addCoins: Int)
}

@Dao
interface GarageDao {
    @Query("SELECT * FROM bikes ORDER BY isPrimaryBike DESC, id DESC")
    fun getAllBikes(): Flow<List<BikeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBike(bike: BikeEntity)

    @Delete
    suspend fun deleteBike(bike: BikeEntity)

    @Query("UPDATE bikes SET currentOdometerKm = :newKm WHERE id = :bikeId")
    suspend fun updateOdometer(bikeId: Int, newKm: Int)
}

@Dao
interface TourDao {
    @Query("SELECT * FROM tours ORDER BY id DESC")
    fun getAllTours(): Flow<List<TourPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTour(tour: TourPlanEntity)

    @Query("UPDATE tours SET isJoinedByMe = :joined, joinedRidersCount = joinedRidersCount + (CASE WHEN :joined THEN 1 ELSE -1 END) WHERE id = :tourId")
    suspend fun toggleTourJoin(tourId: Int, joined: Boolean)
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM service_records WHERE bikeId = :bikeId ORDER BY odometerKm DESC")
    fun getServicesForBike(bikeId: Int): Flow<List<ServiceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(record: ServiceRecordEntity)

    @Query("SELECT * FROM fuel_records WHERE bikeId = :bikeId ORDER BY odometerKm DESC")
    fun getFuelRecordsForBike(bikeId: Int): Flow<List<FuelRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelRecord(record: FuelRecordEntity)
}

@Dao
interface SocialDao {
    @Query("SELECT * FROM community_posts ORDER BY id DESC")
    fun getAllPosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPostEntity)

    @Query("UPDATE community_posts SET isLikedByMe = :isLiked, likesCount = likesCount + (CASE WHEN :isLiked THEN 1 ELSE -1 END) WHERE id = :postId")
    suspend fun toggleLike(postId: Int, isLiked: Boolean)

    @Query("UPDATE community_posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementCommentCount(postId: Int)
}

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_items ORDER BY id DESC")
    fun getAllMarketplaceItems(): Flow<List<MarketplaceItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItem(item: MarketplaceItemEntity)
}

@Dao
interface EmergencyDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY id ASC")
    fun getEmergencyContacts(): Flow<List<EmergencyContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContactEntity)
}

@Dao
interface NearbyRidersDao {
    @Query("SELECT * FROM nearby_riders ORDER BY id ASC")
    fun getNearbyRiders(): Flow<List<NearbyRiderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRider(rider: NearbyRiderEntity)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE (senderName = :riderName AND recipientName = 'Me') OR (senderName = 'Me' AND recipientName = :riderName) ORDER BY id ASC")
    fun getMessagesWithRider(riderName: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)
}
