package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rider_profile")
data class RiderProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Sajid Hasan",
    val phone: String = "+8801712345678",
    val bio: String = "Pulsar N250 Rider | Highway Explorer | Apex Predators Club Admin",
    val city: String = "Dhaka, Bangladesh",
    val ridingExperienceYears: Int = 6,
    val totalKmRidden: Int = 42850,
    val totalToursCompleted: Int = 38,
    val isVerifiedRider: Boolean = true,
    val licenseVerificationStatus: String = "Verified", // Verified, Pending, Unverified
    val nidVerificationStatus: String = "Verified",
    val xpPoints: Int = 2450,
    val coins: Int = 680,
    val level: Int = 12,
    val districtsVisitedCount: Int = 42,
    val avatarDrawable: String = "img_rider_avatar_1785437464733"
)

@Entity(tableName = "bikes")
data class BikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val modelName: String,
    val brand: String,
    val engineCC: Int,
    val color: String,
    val registrationNumber: String,
    val vinNumber: String,
    val engineNumber: String,
    val taxTokenExpiry: String, // e.g. "2026-11-15"
    val fitnessExpiry: String,
    val insuranceExpiry: String,
    val isPpfCoated: Boolean = true,
    val isCeramicCoated: Boolean = true,
    val hasGpsTracker: Boolean = true,
    val currentOdometerKm: Int,
    val lastOilChangeKm: Int,
    val oilChangeIntervalKm: Int = 2000,
    val lastChainLubeKm: Int,
    val chainLubeIntervalKm: Int = 500,
    val isPrimaryBike: Boolean = false,
    val imageDrawable: String = "img_garage_bike_1785437451600"
)

@Entity(tableName = "tours")
data class TourPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val startLocation: String,
    val endLocation: String,
    val waypoints: String, // Comma separated, e.g., "Mawa Expressway, Bhanga, Barishal"
    val date: String,
    val time: String,
    val totalKm: Int,
    val maxRiders: Int,
    val joinedRidersCount: Int,
    val difficulty: String, // Easy, Moderate, Hardcore
    val estimatedBudgetBdt: Int,
    val organizerName: String,
    val status: String = "Upcoming", // Upcoming, In Progress, Completed
    val fuelStops: String,
    val foodStops: String,
    val emergencyContactPhone: String,
    val isJoinedByMe: Boolean = false
)

@Entity(tableName = "service_records")
data class ServiceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bikeId: Int,
    val serviceType: String, // Engine Oil, Brake Pad, Chain Lube, Air Filter, Full Wash
    val date: String,
    val odometerKm: Int,
    val costBdt: Int,
    val serviceCenterName: String,
    val notes: String
)

@Entity(tableName = "fuel_records")
data class FuelRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bikeId: Int,
    val date: String,
    val liters: Float,
    val costBdt: Int,
    val odometerKm: Int,
    val calculatedMileageKmpl: Float
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorAvatar: String,
    val timeAgo: String,
    val content: String,
    val bikeTag: String,
    val tourTag: String,
    val likesCount: Int,
    val commentsCount: Int,
    val isLikedByMe: Boolean = false,
    val category: String = "Ride Story", // Ride Story, Question, Hazard Alert, Meetup
    val postImageDrawable: String? = "img_hero_biker_1785437438109"
)

@Entity(tableName = "marketplace_items")
data class MarketplaceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // Motorcycles, Helmets, Jackets, Gloves, Accessories
    val priceBdt: Int,
    val condition: String, // Brand New, Used - Like New, Used - Good
    val sellerName: String,
    val sellerPhone: String,
    val location: String,
    val description: String,
    val imageDrawable: String = "img_garage_bike_1785437451600"
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val relation: String,
    val phone: String
)

@Entity(tableName = "nearby_riders")
data class NearbyRiderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val distanceKm: String,
    val bikeModel: String,
    val riderLevel: Int = 18,
    val isOnline: Boolean = true,
    val lastActiveTime: String = "Active now",
    val avatarDrawable: String = "img_rider_avatar_1785437464733"
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val recipientName: String, // Or "GROUP"
    val messageText: String,
    val timestamp: String,
    val isFromMe: Boolean,
    val bikeTag: String? = null
)
