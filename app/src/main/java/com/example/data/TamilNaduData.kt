package com.example.data

import com.example.model.CarCategory
import com.example.model.DriverProfile
import com.example.model.TamilNaduLocation
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object TamilNaduData {

    const val SERVICE_REGION = "Tamil Nadu"
    const val BUSINESS_NAME = "DRIVE BEE CABS"
    const val DOWNLOAD_REFERRAL_REWARD_INR = 5
    const val CUSTOMER_REFERRAL_REWARD_INR = 10

    val defaultCenterLat = 11.1271
    val defaultCenterLng = 78.6569

    val popularHubs: List<TamilNaduLocation> = listOf(
        TamilNaduLocation("maa", "Chennai Airport (MAA)", "Chennai", 12.9941, 80.1709),
        TamilNaduLocation("cmbt", "CMBT Koyambedu, Chennai", "Chennai", 13.0694, 80.2054),
        TamilNaduLocation("tnagar", "T. Nagar, Chennai", "Chennai", 13.0418, 80.2341),
        TamilNaduLocation("omr", "OMR Sholinganallur, Chennai", "Chennai", 12.9010, 80.2279),
        TamilNaduLocation("mahab", "Mahabalipuram", "Chengalpattu", 12.6208, 80.1945),
        TamilNaduLocation("pondy", "Pondicherry White Town", "Puducherry Corridor", 11.9341, 79.8306),
        TamilNaduLocation("vellore", "Vellore CMC & Katpadi", "Vellore", 12.9249, 79.1353),
        TamilNaduLocation("trichy", "Trichy Central Bus Stand", "Tiruchirappalli", 10.7980, 78.6805),
        TamilNaduLocation("thanjavur", "Thanjavur Big Temple", "Thanjavur", 10.7828, 79.1318),
        TamilNaduLocation("madurai", "Madurai Periyar & Airport", "Madurai", 9.9195, 78.1193),
        TamilNaduLocation("rameswaram", "Rameswaram Temple", "Ramanathapuram", 9.2876, 79.3129),
        TamilNaduLocation("kodaikanal", "Kodaikanal Lake", "Dindigul", 10.2381, 77.4892),
        TamilNaduLocation("coimbatore", "Coimbatore Junction", "Coimbatore", 10.9974, 76.9669),
        TamilNaduLocation("ooty", "Ooty Charring Cross", "Nilgiris", 11.4102, 76.6950),
        TamilNaduLocation("salem", "Salem New Bus Stand", "Salem", 11.6742, 78.1331),
        TamilNaduLocation("yercaud", "Yercaud Lake", "Salem", 11.7753, 78.2093),
        TamilNaduLocation("erode", "Erode Central", "Erode", 11.3410, 77.7172),
        TamilNaduLocation("tirunelveli", "Tirunelveli Junction", "Tirunelveli", 8.7289, 77.7081),
        TamilNaduLocation("kanyakumari", "Kanyakumari Sunrise Point", "Kanniyakumari", 8.0883, 77.5385)
    )

    data class CorridorPreset(
        val title: String,
        val pickup: TamilNaduLocation,
        val drop: TamilNaduLocation,
        val isOutstation: Boolean
    )

    val popularCorridors: List<CorridorPreset> = listOf(
        CorridorPreset(
            "Chennai Airport → OMR Tech Park",
            popularHubs[0],
            popularHubs[3],
            isOutstation = false
        ),
        CorridorPreset(
            "Chennai → Pondicherry",
            popularHubs[1],
            popularHubs[5],
            isOutstation = true
        ),
        CorridorPreset(
            "Coimbatore → Ooty",
            popularHubs[12],
            popularHubs[13],
            isOutstation = true
        ),
        CorridorPreset(
            "Madurai → Rameswaram",
            popularHubs[9],
            popularHubs[10],
            isOutstation = true
        )
    )

    // Initial fleet roster structured for future multi-driver real-time backend expansion
    val initialDriverFleet: List<DriverProfile> = listOf(
        DriverProfile(
            id = "drv_01",
            name = "Karthik Sundaram",
            district = "Chennai",
            carCategory = CarCategory.SEDAN,
            vehicleModel = "Maruti Dzire Silver",
            registrationNumber = "TN 09 DB 4012",
            rating = 4.9,
            completedTrips = 842,
            isAvailable = true
        ),
        DriverProfile(
            id = "drv_02",
            name = "Senthil Murugan",
            district = "Coimbatore",
            carCategory = CarCategory.SUV,
            vehicleModel = "Toyota Innova Crysta",
            registrationNumber = "TN 38 DB 7721",
            rating = 4.95,
            completedTrips = 1120,
            isAvailable = true
        ),
        DriverProfile(
            id = "drv_03",
            name = "Prakash Natarajan",
            district = "Madurai",
            carCategory = CarCategory.MINI,
            vehicleModel = "Maruti Swift VXi",
            registrationNumber = "TN 58 DB 2190",
            rating = 4.85,
            completedTrips = 615,
            isAvailable = true
        ),
        DriverProfile(
            id = "drv_04",
            name = "Aravind Rajendran",
            district = "Tiruchirappalli",
            carCategory = CarCategory.TRAVELLER,
            vehicleModel = "Force Tempo Traveller 12S",
            registrationNumber = "TN 45 DB 9088",
            rating = 4.92,
            completedTrips = 490,
            isAvailable = true
        ),
        DriverProfile(
            id = "drv_05",
            name = "Vignesh Kumar",
            district = "Salem",
            carCategory = CarCategory.SEDAN,
            vehicleModel = "Toyota Etios Platinum",
            registrationNumber = "TN 30 DB 5534",
            rating = 4.88,
            completedTrips = 730,
            isAvailable = true
        )
    )

    /**
     * Estimates driving road distance in KM from two coordinates using Haversine * 1.24 Tamil Nadu road curvature factor.
     */
    fun estimateRoadDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val straightKm = earthRadiusKm * c
        val roadAdjusted = straightKm * 1.24
        return ((roadAdjusted * 10.0).roundToInt() / 10.0).coerceAtLeast(1.0)
    }
}
