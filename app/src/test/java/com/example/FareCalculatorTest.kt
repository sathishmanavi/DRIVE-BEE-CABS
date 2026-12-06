package com.example

import com.example.data.FareCalculator
import com.example.data.TamilNaduData
import com.example.model.CarCategory
import com.example.model.OutstationMode
import com.example.model.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FareCalculatorTest {

    @Test
    fun localRide_withinIncludedKm_chargesBaseFareOnly() {
        val breakdown = FareCalculator.calculateFare(
            tripType = TripType.LOCAL,
            outstationMode = OutstationMode.ONE_WAY,
            carCategory = CarCategory.SEDAN,
            distanceKm = 3.5,
            walletCreditAvailableInr = 0,
            redeemWalletCredit = false
        )
        assertEquals(220, breakdown.baseFareInr)
        assertEquals(0, breakdown.distanceFareInr)
        assertEquals(220, breakdown.totalFareInr)
    }

    @Test
    fun localRide_exceedingIncludedKm_addsPerKmCharge() {
        val breakdown = FareCalculator.calculateFare(
            tripType = TripType.LOCAL,
            outstationMode = OutstationMode.ONE_WAY,
            carCategory = CarCategory.MINI,
            distanceKm = 14.0,
            walletCreditAvailableInr = 15,
            redeemWalletCredit = true
        )
        // Base 160 + (10 km * 15) = 310 - 15 wallet = 295
        assertEquals(310, breakdown.subtotalInr)
        assertEquals(15, breakdown.referralDiscountInr)
        assertEquals(295, breakdown.totalFareInr)
    }

    @Test
    fun outstationOneWay_enforcesMinimumKmAndAddsDriverBatta() {
        val breakdown = FareCalculator.calculateFare(
            tripType = TripType.OUTSTATION,
            outstationMode = OutstationMode.ONE_WAY,
            carCategory = CarCategory.SUV,
            distanceKm = 100.0,
            walletCreditAvailableInr = 0,
            redeemWalletCredit = false
        )
        // Min 150 km * 21 = 3150 + 500 batta = 3650
        assertEquals(150.0, breakdown.billedKm, 0.01)
        assertEquals(3150, breakdown.distanceFareInr)
        assertEquals(500, breakdown.driverBattaInr)
        assertEquals(3650, breakdown.totalFareInr)
    }

    @Test
    fun tamilNaduRoadDistance_chennaiToPondy_isRealistic() {
        val chennai = TamilNaduData.popularHubs[1]
        val pondy = TamilNaduData.popularHubs[5]
        val km = TamilNaduData.estimateRoadDistanceKm(
            chennai.latitude,
            chennai.longitude,
            pondy.latitude,
            pondy.longitude
        )
        assertTrue("Expected Chennai-Pondy road distance > 130 km, got $km", km in 130.0..190.0)
    }
}
