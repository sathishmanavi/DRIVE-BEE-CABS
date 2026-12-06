package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedDeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val addressLabel: String
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): ResolvedDeviceLocation? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val location = suspendCancellableCoroutine<Location?> { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(loc)
                    } else {
                        client.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    client.lastLocation
                        .addOnSuccessListener { last -> cont.resume(last) }
                        .addOnFailureListener { cont.resume(null) }
                }
        } ?: return null

        val label = reverseGeocodeAddress(context, location.latitude, location.longitude)
        return ResolvedDeviceLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            addressLabel = label
        )
    }

    suspend fun reverseGeocodeAddress(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String = withContext(Dispatchers.IO) {
        val fallbackCoords = String.format(
            Locale.US,
            "GPS Pin (%.4f, %.4f), Tamil Nadu",
            latitude,
            longitude
        )
        if (!Geocoder.isPresent()) return@withContext fallbackCoords
        val geocoder = Geocoder(context, Locale.getDefault())

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { list ->
                        val addr = list.firstOrNull()
                        val parts = listOfNotNull(
                            addr?.subLocality ?: addr?.thoroughfare,
                            addr?.locality ?: addr?.subAdminArea,
                            addr?.adminArea
                        ).distinct().filter { it.isNotBlank() }
                        cont.resume(
                            if (parts.isNotEmpty()) parts.joinToString(", ") else fallbackCoords
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val list = geocoder.getFromLocation(latitude, longitude, 1)
                val addr = list?.firstOrNull()
                val parts = listOfNotNull(
                    addr?.subLocality ?: addr?.thoroughfare,
                    addr?.locality ?: addr?.subAdminArea,
                    addr?.adminArea
                ).distinct().filter { it.isNotBlank() }
                if (parts.isNotEmpty()) parts.joinToString(", ") else fallbackCoords
            }
        }.getOrDefault(fallbackCoords)
    }
}
