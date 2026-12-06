package com.example.model

enum class TripType(val label: String, val subtitle: String) {
    LOCAL("Local", "City & Hourly Rides"),
    OUTSTATION("Outstation", "Intercity Tamil Nadu")
}

enum class OutstationMode(val label: String) {
    ONE_WAY("One-Way Drop"),
    ROUND_TRIP("Round Trip")
}

enum class CarCategory(
    val id: String,
    val displayName: String,
    val exampleModels: String,
    val seats: Int,
    val luggageBags: Int,
    val localBaseFareInr: Int,
    val localIncludedKm: Int,
    val localRatePerKmInr: Int,
    val outstationOneWayPerKmInr: Int,
    val outstationRoundTripPerKmInr: Int,
    val outstationDriverBattaInr: Int,
    val outstationMinKmPerDay: Int,
    val tagline: String
) {
    MINI(
        id = "mini",
        displayName = "Bee Mini",
        exampleModels = "Swift • Celerio • Tiago",
        seats = 4,
        luggageBags = 2,
        localBaseFareInr = 160,
        localIncludedKm = 4,
        localRatePerKmInr = 15,
        outstationOneWayPerKmInr = 14,
        outstationRoundTripPerKmInr = 13,
        outstationDriverBattaInr = 350,
        outstationMinKmPerDay = 130,
        tagline = "Agile AC Hatchback"
    ),
    SEDAN(
        id = "sedan",
        displayName = "Bee Executive Sedan",
        exampleModels = "Dzire • Etios • Honda City",
        seats = 4,
        luggageBags = 3,
        localBaseFareInr = 220,
        localIncludedKm = 4,
        localRatePerKmInr = 18,
        outstationOneWayPerKmInr = 16,
        outstationRoundTripPerKmInr = 14,
        outstationDriverBattaInr = 400,
        outstationMinKmPerDay = 130,
        tagline = "Signature Silver Sedan"
    ),
    SUV(
        id = "suv",
        displayName = "Bee Luxury SUV",
        exampleModels = "Innova Crysta • Ertiga",
        seats = 7,
        luggageBags = 5,
        localBaseFareInr = 320,
        localIncludedKm = 4,
        localRatePerKmInr = 24,
        outstationOneWayPerKmInr = 21,
        outstationRoundTripPerKmInr = 19,
        outstationDriverBattaInr = 500,
        outstationMinKmPerDay = 150,
        tagline = "Executive 7-Seater"
    ),
    TRAVELLER(
        id = "traveller",
        displayName = "Bee Royal Van",
        exampleModels = "Force Tempo Traveller 12S",
        seats = 12,
        luggageBags = 10,
        localBaseFareInr = 550,
        localIncludedKm = 4,
        localRatePerKmInr = 32,
        outstationOneWayPerKmInr = 28,
        outstationRoundTripPerKmInr = 26,
        outstationDriverBattaInr = 650,
        outstationMinKmPerDay = 200,
        tagline = "Group & Corporate Coach"
    )
}

data class TamilNaduLocation(
    val id: String,
    val name: String,
    val district: String,
    val latitude: Double,
    val longitude: Double,
    val isMajorHub: Boolean = true
)

data class DriverProfile(
    val id: String,
    val name: String,
    val district: String,
    val carCategory: CarCategory,
    val vehicleModel: String,
    val registrationNumber: String,
    val rating: Double,
    val completedTrips: Int,
    val isAvailable: Boolean
)

data class FareBreakdown(
    val baseFareInr: Int,
    val distanceFareInr: Int,
    val driverBattaInr: Int,
    val referralDiscountInr: Int,
    val subtotalInr: Int,
    val totalFareInr: Int,
    val billedKm: Double,
    val ratePerKmInr: Int,
    val billingNote: String
)

data class BookingRecord(
    val bookingId: String,
    val customerName: String,
    val mobileNumber: String,
    val pickupLocation: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val dropLocation: String,
    val dropLat: Double,
    val dropLng: Double,
    val tripType: TripType,
    val outstationMode: OutstationMode,
    val carCategory: CarCategory,
    val distanceKm: Double,
    val estimatedFareInr: Int,
    val referralCodeTracked: String,
    val referralDiscountAppliedInr: Int,
    val customerReferralRewardEarnedInr: Int,
    val assignedDriverName: String,
    val assignedVehiclePlate: String,
    val createdAtDisplay: String
)

data class ReferralWalletState(
    val userReferralCode: String = "DBEE-TN05",
    val walletBalanceInr: Int = 0,
    val downloadBonusClaimed: Boolean = false,
    val customerReferralsCount: Int = 0,
    val totalReferralRewardsEarnedInr: Int = 0
)
