package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RiderProfileEntity::class,
        BikeEntity::class,
        TourPlanEntity::class,
        ServiceRecordEntity::class,
        FuelRecordEntity::class,
        CommunityPostEntity::class,
        MarketplaceItemEntity::class,
        EmergencyContactEntity::class,
        NearbyRiderEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun riderDao(): RiderDao
    abstract fun garageDao(): GarageDao
    abstract fun tourDao(): TourDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun socialDao(): SocialDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun emergencyDao(): EmergencyDao
    abstract fun nearbyRidersDao(): NearbyRidersDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ridehub_bikerverse.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }

            private suspend fun populateInitialData(db: AppDatabase) {
                // 1. Rider Profile
                db.riderDao().insertOrUpdateProfile(
                    RiderProfileEntity(
                        id = 1,
                        name = "Tanvir Ahmed",
                        phone = "+880 1711-987654",
                        bio = "Apex Predators BD | Yamaha MT-15 V2 & Bajaj Pulsar N250 | Weekend Highway Cruiser",
                        city = "Dhaka, Bangladesh",
                        ridingExperienceYears = 5,
                        totalKmRidden = 36420,
                        totalToursCompleted = 29,
                        isVerifiedRider = true,
                        licenseVerificationStatus = "Verified",
                        nidVerificationStatus = "Verified",
                        xpPoints = 3450,
                        coins = 820,
                        level = 14,
                        districtsVisitedCount = 38,
                        avatarDrawable = "img_rider_avatar_1785437464733"
                    )
                )

                // 2. Initial Bikes in Garage
                val bike1 = BikeEntity(
                    id = 1,
                    modelName = "Yamaha MT-15 V2",
                    brand = "Yamaha",
                    engineCC = 155,
                    color = "Cyan Storm",
                    registrationNumber = "Dhaka Metro LA-34-5892",
                    vinNumber = "ME1RG653K00123984",
                    engineNumber = "G3J3E0098712",
                    taxTokenExpiry = "2027-03-20",
                    fitnessExpiry = "2027-03-20",
                    insuranceExpiry = "2026-12-10",
                    isPpfCoated = true,
                    isCeramicCoated = true,
                    hasGpsTracker = true,
                    currentOdometerKm = 14200,
                    lastOilChangeKm = 13500,
                    oilChangeIntervalKm = 2000,
                    lastChainLubeKm = 14000,
                    chainLubeIntervalKm = 500,
                    isPrimaryBike = true,
                    imageDrawable = "img_garage_bike_1785437451600"
                )
                val bike2 = BikeEntity(
                    id = 2,
                    modelName = "Bajaj Pulsar N250",
                    brand = "Bajaj",
                    engineCC = 250,
                    color = "Brooklyn Black",
                    registrationNumber = "Dhaka Metro HA-12-9011",
                    vinNumber = "MD2A12CX987654321",
                    engineNumber = "N250E99812",
                    taxTokenExpiry = "2026-09-15",
                    fitnessExpiry = "2026-09-15",
                    insuranceExpiry = "2026-08-01",
                    isPpfCoated = false,
                    isCeramicCoated = true,
                    hasGpsTracker = true,
                    currentOdometerKm = 22220,
                    lastOilChangeKm = 21000,
                    oilChangeIntervalKm = 2500,
                    lastChainLubeKm = 22100,
                    chainLubeIntervalKm = 500,
                    isPrimaryBike = false,
                    imageDrawable = "img_hero_biker_1785437438109"
                )
                db.garageDao().insertBike(bike1)
                db.garageDao().insertBike(bike2)

                // 3. Service Records
                db.maintenanceDao().insertService(
                    ServiceRecordEntity(
                        bikeId = 1,
                        serviceType = "Engine Oil & Filter Change",
                        date = "2026-07-10",
                        odometerKm = 13500,
                        costBdt = 1450,
                        serviceCenterName = "Yamaha Flagship Centre Tejgaon",
                        notes = "Changed Motul 7100 10W40 Full Synthetic oil and OEM oil filter."
                    )
                )
                db.maintenanceDao().insertService(
                    ServiceRecordEntity(
                        bikeId = 1,
                        serviceType = "Chain Clean & Lube",
                        date = "2026-07-25",
                        odometerKm = 14000,
                        costBdt = 350,
                        serviceCenterName = "DIY Garage",
                        notes = "Cleaned with kerosene and applied Motul C4 Chain Lube."
                    )
                )

                // 4. Fuel Records
                db.maintenanceDao().insertFuelRecord(
                    FuelRecordEntity(
                        bikeId = 1,
                        date = "2026-07-28",
                        liters = 9.2f,
                        costBdt = 1200,
                        odometerKm = 14200,
                        calculatedMileageKmpl = 43.5f
                    )
                )

                // 5. Initial Tours
                db.tourDao().insertTour(
                    TourPlanEntity(
                        id = 1,
                        title = "Mawa Expressway Morning Breakfast Run",
                        startLocation = "Tejgaon Flyover, Dhaka",
                        endLocation = "Padma Bridge Service Area, Mawa",
                        waypoints = "Postogola, Mawa Toll Plaza",
                        date = "2026-08-01",
                        time = "05:30 AM",
                        totalKm = 110,
                        maxRiders = 15,
                        joinedRidersCount = 11,
                        difficulty = "Easy",
                        estimatedBudgetBdt = 800,
                        organizerName = "Tanvir Ahmed (Apex Predators BD)",
                        status = "Upcoming",
                        fuelStops = "Mawa Highway Petrol Pump",
                        foodStops = "Project Hilsa Restaurant",
                        emergencyContactPhone = "+8801711987654",
                        isJoinedByMe = true
                    )
                )
                db.tourDao().insertTour(
                    TourPlanEntity(
                        id = 2,
                        title = "Srimangal Tea Garden Grand Highway Tour",
                        startLocation = "Kanchpur Bridge, Dhaka",
                        endLocation = "Grand Sultan Resort, Srimangal",
                        waypoints = "Bhairab, Brahmanbaria, Shayestaganj",
                        date = "2026-08-14",
                        time = "06:00 AM",
                        totalKm = 390,
                        maxRiders = 20,
                        joinedRidersCount = 16,
                        difficulty = "Moderate",
                        estimatedBudgetBdt = 4500,
                        organizerName = "Sylhet Bikers Club",
                        status = "Upcoming",
                        fuelStops = "Bhairab Highway Pump, Shayestaganj Fuel Station",
                        foodStops = "Kutum Bari Bhairab, Seven Color Tea Cabin",
                        emergencyContactPhone = "+8801812345678",
                        isJoinedByMe = false
                    )
                )
                db.tourDao().insertTour(
                    TourPlanEntity(
                        id = 3,
                        title = "Bandarban Thanchi Extreme Offroad Expedition",
                        startLocation = "Chittagong City Center",
                        endLocation = "Thanchi, Bandarban",
                        waypoints = "Keranihat, Bandarban Town, Chimbuk Hill",
                        date = "2026-09-05",
                        time = "05:00 AM",
                        totalKm = 520,
                        maxRiders = 10,
                        joinedRidersCount = 8,
                        difficulty = "Hardcore",
                        estimatedBudgetBdt = 8500,
                        organizerName = "Hill Riders Association",
                        status = "Upcoming",
                        fuelStops = "Bandarban Town Pump",
                        foodStops = "Chimbuk Hill View Restaurant",
                        emergencyContactPhone = "+8801912345678",
                        isJoinedByMe = false
                    )
                )

                // 6. Community Posts
                db.socialDao().insertPost(
                    CommunityPostEntity(
                        id = 1,
                        authorName = "Rafiqul Islam",
                        authorAvatar = "img_rider_avatar_1785437464733",
                        timeAgo = "2 hrs ago",
                        content = "Just wrapped up an incredible 250km monsoon ride across Sylhet highway! The MT-15 handled wet roads with absolute stability. Always remember to maintain proper tyre pressure and wear full gear on highways. 🏍️💨 #RainRide #YamahaMT15 #BikerVerse",
                        bikeTag = "Yamaha MT-15 V2",
                        tourTag = "Sylhet Monsoon Run",
                        likesCount = 142,
                        commentsCount = 28,
                        isLikedByMe = true,
                        category = "Ride Story",
                        postImageDrawable = "img_hero_biker_1785437438109"
                    )
                )
                db.socialDao().insertPost(
                    CommunityPostEntity(
                        id = 2,
                        authorName = "Mehedi Hasan",
                        authorAvatar = "img_rider_avatar_1785437464733",
                        timeAgo = "5 hrs ago",
                        content = "⚠️ ROAD HAZARD ALERT: Heavy construction ongoing near Kanchpur Bridge southbound lane. Gravel on turns. Riders please slow down and keep safe distance!",
                        bikeTag = "Suzuki GIXR SF 250",
                        tourTag = "Dhaka-Chittagong Highway",
                        likesCount = 89,
                        commentsCount = 15,
                        isLikedByMe = false,
                        category = "Hazard Alert",
                        postImageDrawable = null
                    )
                )

                // 7. Marketplace Items
                db.marketplaceDao().insertMarketplaceItem(
                    MarketplaceItemEntity(
                        id = 1,
                        title = "HJC RPHA 11 Anti-Fog Carbon Helmet (Size L)",
                        category = "Helmets",
                        priceBdt = 28500,
                        condition = "Used - Like New",
                        sellerName = "Kamrul Ahsan",
                        sellerPhone = "+8801700001122",
                        location = "Tejgaon, Dhaka",
                        description = "Mint condition HJC carbon helmet with dark smoke visor and Pinlock insert. Used only for 2 tours.",
                        imageDrawable = "img_garage_bike_1785437451600"
                    )
                )
                db.marketplaceDao().insertMarketplaceItem(
                    MarketplaceItemEntity(
                        id = 2,
                        title = "Alpinestars T-GP Plus R v3 Waterproof Riding Jacket",
                        category = "Jackets",
                        priceBdt = 16500,
                        condition = "Brand New",
                        sellerName = "GearUp Bangladesh",
                        sellerPhone = "+8801811223344",
                        location = "Uttara, Dhaka",
                        description = "100% Original Alpinestars jacket with CE Level 2 shoulder and elbow armor. All sizes available.",
                        imageDrawable = "img_hero_biker_1785437438109"
                    )
                )

                // 8. Emergency Contacts
                db.emergencyDao().insertContact(
                    EmergencyContactEntity(id = 1, name = "Father", relation = "Family", phone = "+8801711112233")
                )
                db.emergencyDao().insertContact(
                    EmergencyContactEntity(id = 2, name = "Rider Club Lead (Farhan)", relation = "Club Lead", phone = "+8801811998877")
                )

                // 9. Nearby Riders
                db.nearbyRidersDao().insertRider(
                    NearbyRiderEntity(id = 1, name = "Ariful S.", distanceKm = "2.4km", bikeModel = "Yamaha R15 V4", riderLevel = 24)
                )
                db.nearbyRidersDao().insertRider(
                    NearbyRiderEntity(id = 2, name = "Kamrul T.", distanceKm = "4.1km", bikeModel = "Suzuki Gixxer SF", riderLevel = 19)
                )
                db.nearbyRidersDao().insertRider(
                    NearbyRiderEntity(id = 3, name = "Fahim R.", distanceKm = "5.8km", bikeModel = "KTM Duke 200", riderLevel = 31)
                )

                // 10. Sample Chat Messages
                db.chatDao().insertMessage(
                    ChatMessageEntity(senderName = "Ariful S.", recipientName = "Me", messageText = "Assalamu Alaikum brother! Are you heading towards Mawa Expressway today?", timestamp = "10:14 AM", isFromMe = false)
                )
                db.chatDao().insertMessage(
                    ChatMessageEntity(senderName = "Me", recipientName = "Ariful S.", messageText = "Walaikum Assalam! Yes, starting around 11:30 AM from Tejgaon.", timestamp = "10:16 AM", isFromMe = true)
                )
                db.chatDao().insertMessage(
                    ChatMessageEntity(senderName = "Ariful S.", recipientName = "Me", messageText = "Awesome! Let's ride together. I'm on Yamaha R15 V4.", timestamp = "10:18 AM", isFromMe = false)
                )
            }
        }
    }
}
