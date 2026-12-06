package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.TamilNaduData
import com.example.ui.components.TamilNaduMapView
import com.example.ui.theme.EmeraldConfirm
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.NavyDeepSlate
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.SoftIceSurface
import com.example.viewmodel.BookingViewModel
import com.example.viewmodel.DriveBeeUiState
import com.example.viewmodel.MapPinMode

@Composable
fun MapScreen(
    uiState: DriveBeeUiState,
    viewModel: BookingViewModel,
    onApplyRouteToBooking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.useCurrentGpsAsPickup(context)
        }
    }

    fun requestGps() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            viewModel.useCurrentGpsAsPickup(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Mode selector: Tap Map for Pickup vs Drop
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { viewModel.setMapPinMode(MapPinMode.PICKUP) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.mapPinMode == MapPinMode.PICKUP) NavyMidnight else PureWhite,
                    border = BorderStroke(1.dp, SilverMetallic),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("map_mode_pickup")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TripOrigin,
                            contentDescription = null,
                            tint = if (uiState.mapPinMode == MapPinMode.PICKUP) EmeraldConfirm else NavyMidnight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tap Map: Pickup",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.mapPinMode == MapPinMode.PICKUP) PureWhite else NavyMidnight
                        )
                    }
                }

                Surface(
                    onClick = { viewModel.setMapPinMode(MapPinMode.DROP) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (uiState.mapPinMode == MapPinMode.DROP) NavyMidnight else PureWhite,
                    border = BorderStroke(1.dp, SilverMetallic),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("map_mode_drop")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = if (uiState.mapPinMode == MapPinMode.DROP) ErrorCrimson else NavyMidnight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tap Map: Drop",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.mapPinMode == MapPinMode.DROP) PureWhite else NavyMidnight
                        )
                    }
                }
            }

            // Popular Tamil Nadu Corridors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TamilNaduData.popularCorridors.forEach { preset ->
                    FilterChip(
                        selected = uiState.pickupText == preset.pickup.name &&
                            uiState.dropText == preset.drop.name,
                        onClick = { viewModel.applyCorridorPreset(preset) },
                        label = { Text(preset.title, style = MaterialTheme.typography.bodySmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyMidnight,
                            selectedLabelColor = PureWhite,
                            containerColor = PureWhite,
                            labelColor = NavyMidnight
                        )
                    )
                }
            }

            // Interactive OpenStreetMap Canvas + Floating GPS Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                TamilNaduMapView(
                    pickupLat = uiState.pickupLat,
                    pickupLng = uiState.pickupLng,
                    pickupLabel = uiState.pickupText,
                    dropLat = uiState.dropLat,
                    dropLng = uiState.dropLng,
                    dropLabel = uiState.dropText,
                    currentGpsLat = uiState.currentGpsLat,
                    currentGpsLng = uiState.currentGpsLng,
                    interactive = true,
                    onMapTap = { lat, lng ->
                        viewModel.onMapCoordinatePicked(context, lat, lng)
                    },
                    modifier = Modifier.fillMaxSize()
                )

                FloatingActionButton(
                    onClick = { requestGps() },
                    containerColor = NavyMidnight,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                        .testTag("gps_locate_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Locate Current GPS Position"
                    )
                }
            }

            // Route Summary & Apply CTA
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SilverMetallic)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Pickup: ${uiState.pickupText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyMidnight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Drop: ${uiState.dropText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyDeepSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SoftIceSurface
                        ) {
                            Text(
                                text = "${uiState.distanceKmText} KM • Est. ₹${uiState.fareBreakdown.totalFareInr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyMidnight,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Button(
                            onClick = onApplyRouteToBooking,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyMidnight,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("apply_route_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Route")
                        }
                    }
                }
            }
        }
    }
}
