package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.BuildConfig
import com.example.model.BookingRecord
import com.example.model.TripType
import java.net.URLEncoder
import java.util.Locale

object WhatsAppHelper {

    fun buildBookingMessage(booking: BookingRecord): String {
        val tripLabel = if (booking.tripType == TripType.OUTSTATION) {
            "${booking.tripType.label} (${booking.outstationMode.label})"
        } else {
            booking.tripType.label
        }
        val referralLine = if (booking.referralCodeTracked.isNotBlank()) {
            "Referral Code: ${booking.referralCodeTracked} (₹10 Referral Tracked)"
        } else {
            "Referral Code: None"
        }
        val discountLine = if (booking.referralDiscountAppliedInr > 0) {
            "Wallet Credit Applied: -₹${booking.referralDiscountAppliedInr}\n"
        } else {
            ""
        }

        return buildString {
            appendLine("*DRIVE BEE CABS - TAXI BOOKING*")
            appendLine("Service Region: Tamil Nadu")
            appendLine("Booking ID: ${booking.bookingId}")
            appendLine("--------------------------------")
            appendLine("Customer: ${booking.customerName}")
            appendLine("Mobile: +91 ${booking.mobileNumber}")
            appendLine("Trip Type: $tripLabel")
            appendLine("Pickup: ${booking.pickupLocation}")
            appendLine("Drop: ${booking.dropLocation}")
            appendLine("Car Selected: ${booking.carCategory.displayName} (${booking.carCategory.exampleModels})")
            appendLine("Distance: ${String.format(Locale.US, "%.1f", booking.distanceKm)} KM")
            append(discountLine)
            appendLine("Estimated Fare: ₹${booking.estimatedFareInr}")
            appendLine("Assigned Unit: ${booking.assignedDriverName} (${booking.assignedVehiclePlate})")
            appendLine(referralLine)
            appendLine("--------------------------------")
            append("Please confirm pickup availability.")
        }
    }

    fun buildReferralShareMessage(userReferralCode: String): String {
        return "Book luxury local & outstation cabs across Tamil Nadu with *DRIVE BEE CABS*! " +
            "Download & use my referral code *$userReferralCode* to get ₹5 download reward and ₹10 customer referral reward on bookings."
    }

    fun sendBookingToWhatsApp(context: Context, booking: BookingRecord) {
        val message = buildBookingMessage(booking)
        openWhatsAppWithText(context, message)
    }

    fun shareReferralOnWhatsApp(context: Context, referralCode: String) {
        val message = buildReferralShareMessage(referralCode)
        openWhatsAppWithText(context, message)
    }

    fun openExternalMapRoute(
        context: Context,
        pickupLat: Double,
        pickupLng: Double,
        dropLat: Double,
        dropLng: Double,
        dropLabel: String
    ) {
        val geoUri = Uri.parse(
            "geo:$dropLat,$dropLng?q=$dropLat,$dropLng(${Uri.encode(dropLabel)})"
        )
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
        val fallbackWebUri = Uri.parse(
            "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route=$pickupLat%2C$pickupLng%3B$dropLat%2C$dropLng"
        )
        runCatching {
            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                context.startActivity(Intent(Intent.ACTION_VIEW, fallbackWebUri))
            }
        }.onFailure {
            Toast.makeText(context, "No map viewer available on device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openWhatsAppWithText(context: Context, message: String) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val dispatchNumber = runCatching {
            val field = BuildConfig::class.java.getField("DISPATCH_WHATSAPP_NUMBER")
            (field.get(null) as? String).orEmpty().filter { it.isDigit() }
        }.getOrDefault("")

        val waUrl = if (dispatchNumber.length >= 10) {
            "https://wa.me/$dispatchNumber?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }

        val waViewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        runCatching {
            if (waViewIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waViewIntent)
            } else {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                context.startActivity(
                    Intent.createChooser(shareIntent, "Send DRIVE BEE CABS Booking")
                )
            }
        }.onFailure {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            runCatching {
                context.startActivity(
                    Intent.createChooser(shareIntent, "Send DRIVE BEE CABS Booking")
                )
            }.onFailure {
                Toast.makeText(context, "Unable to open WhatsApp or share sheet", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
}
