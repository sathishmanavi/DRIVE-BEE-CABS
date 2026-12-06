package com.example.data

import com.example.model.CarCategory
import com.example.model.FareBreakdown
import com.example.model.OutstationMode
import com.example.model.TripType
import kotlin.math.max
import kotlin.math.roundToInt

object FareCalculator {

    fun calculateFare(
        tripType: TripType,
        outstationMode: OutstationMode,
        carCategory: CarCategory,
        distanceKm: Double,
        walletCreditAvailableInr: Int,
        redeemWalletCredit: Boolean
    ): FareBreakdown {
        val safeKm = distanceKm.coerceAtLeast(0.0)

        return when (tripType) {
            TripType.LOCAL -> {
                val baseFare = carCategory.localBaseFareInr
                val extraKm = max(0.0, safeKm - carCategory.localIncludedKm)
                val distanceFare = (extraKm * carCategory.localRatePerKmInr).roundToInt()
                val subtotal = baseFare + distanceFare
                val discount = if (redeemWalletCredit) minOf(walletCreditAvailableInr, subtotal) else 0
                val total = max(0, subtotal - discount)

                FareBreakdown(
                    baseFareInr = baseFare,
                    distanceFareInr = distanceFare,
                    driverBattaInr = 0,
                    referralDiscountInr = discount,
                    subtotalInr = subtotal,
                    totalFareInr = total,
                    billedKm = safeKm,
                    ratePerKmInr = carCategory.localRatePerKmInr,
                    billingNote = "Includes first ${carCategory.localIncludedKm} km • ₹${carCategory.localRatePerKmInr}/km thereafter"
                )
            }

            TripType.OUTSTATION -> {
                val rate = if (outstationMode == OutstationMode.ONE_WAY) {
                    carCategory.outstationOneWayPerKmInr
                } else {
                    carCategory.outstationRoundTripPerKmInr
                }
                val rawEffectiveKm = if (outstationMode == OutstationMode.ROUND_TRIP) {
                    safeKm * 2.0
                } else {
                    safeKm
                }
                val billedKm = if (safeKm > 0.0) {
                    max(rawEffectiveKm, carCategory.outstationMinKmPerDay.toDouble())
                } else {
                    0.0
                }
                val distanceFare = (billedKm * rate).roundToInt()
                val batta = if (safeKm > 0.0) carCategory.outstationDriverBattaInr else 0
                val subtotal = distanceFare + batta
                val discount = if (redeemWalletCredit) minOf(walletCreditAvailableInr, subtotal) else 0
                val total = max(0, subtotal - discount)

                FareBreakdown(
                    baseFareInr = 0,
                    distanceFareInr = distanceFare,
                    driverBattaInr = batta,
                    referralDiscountInr = discount,
                    subtotalInr = subtotal,
                    totalFareInr = total,
                    billedKm = billedKm,
                    ratePerKmInr = rate,
                    billingNote = "${outstationMode.label} • Min ${carCategory.outstationMinKmPerDay} km/day + ₹$batta driver batta"
                )
            }
        }
    }
}
