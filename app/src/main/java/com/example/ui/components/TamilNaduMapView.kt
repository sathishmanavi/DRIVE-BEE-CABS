package com.example.ui.components

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.NavyRoyal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMetallic
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/**
 * Interactive Tamil Nadu map powered by OpenStreetMap (osmdroid).
 * Requires ZERO Google Maps API key and supports live pickup/drop pins,
 * GPS current location marker, route polyline, and tap-to-pin coordinates.
 */
@Composable
fun TamilNaduMapView(
    pickupLat: Double,
    pickupLng: Double,
    pickupLabel: String,
    dropLat: Double,
    dropLng: Double,
    dropLabel: String,
    currentGpsLat: Double?,
    currentGpsLng: Double?,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    onMapTap: ((Double, Double) -> Unit)? = null
) {
    val isInspection = LocalInspectionMode.current
    if (isInspection) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(NavyMidnight)
                .border(1.dp, SilverMetallic, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tamil Nadu Route Map Preview",
                color = PureWhite,
                style = MaterialTheme.typography.labelLarge
            )
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(interactive)
            zoomController.setVisibility(
                if (interactive) {
                    CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT
                } else {
                    CustomZoomButtonsController.Visibility.NEVER
                }
            )
            // Subtle cool silver/slate tint to harmonize tiles with Navy/Silver theme
            val matrix = ColorMatrix().apply { setSaturation(0.75f) }
            overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(matrix))
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(NavyRoyal)
            .border(1.dp, SilverMetallic, RoundedCornerShape(18.dp))
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.overlays.clear()

                val pickupPoint = GeoPoint(pickupLat, pickupLng)
                val dropPoint = GeoPoint(dropLat, dropLng)

                // Route line between pickup and drop
                val routeLine = Polyline(view).apply {
                    setPoints(listOf(pickupPoint, dropPoint))
                    outlinePaint.apply {
                        color = NavyMidnight.toArgb()
                        strokeWidth = 9f
                        strokeCap = Paint.Cap.ROUND
                        isAntiAlias = true
                    }
                }
                view.overlays.add(routeLine)

                // Pickup marker
                val pickupMarker = Marker(view).apply {
                    position = pickupPoint
                    title = "Pickup: $pickupLabel"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                view.overlays.add(pickupMarker)

                // Drop marker
                val dropMarker = Marker(view).apply {
                    position = dropPoint
                    title = "Drop: $dropLabel"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                view.overlays.add(dropMarker)

                // Current GPS location marker if captured
                if (currentGpsLat != null && currentGpsLng != null) {
                    val gpsMarker = Marker(view).apply {
                        position = GeoPoint(currentGpsLat, currentGpsLng)
                        title = "Your GPS Location"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    }
                    view.overlays.add(gpsMarker)
                }

                // Tap listener for map pinning
                if (interactive && onMapTap != null) {
                    val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            p?.let { onMapTap(it.latitude, it.longitude) }
                            return true
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    })
                    view.overlays.add(0, eventsOverlay)
                }

                // Frame both points comfortably
                val minLat = minOf(pickupLat, dropLat)
                val maxLat = maxOf(pickupLat, dropLat)
                val minLon = minOf(pickupLng, dropLng)
                val maxLon = maxOf(pickupLng, dropLng)
                if (maxLat - minLat < 0.01 && maxLon - minLon < 0.01) {
                    view.controller.setZoom(13.5)
                    view.controller.setCenter(pickupPoint)
                } else {
                    val latPad = (maxLat - minLat) * 0.28 + 0.04
                    val lonPad = (maxLon - minLon) * 0.28 + 0.04
                    val box = BoundingBox(
                        (maxLat + latPad).coerceAtMost(85.0),
                        (maxLon + lonPad).coerceAtMost(180.0),
                        (minLat - latPad).coerceAtLeast(-85.0),
                        (minLon - lonPad).coerceAtLeast(-180.0)
                    )
                    view.post {
                        runCatching { view.zoomToBoundingBox(box, true, 48) }
                    }
                }
                view.invalidate()
            }
        )

        // Subtle attribution badge required by OpenStreetMap usage terms
        Text(
            text = "© OpenStreetMap • Tamil Nadu GPS",
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(NavyMidnight.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
