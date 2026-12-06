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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.TamilNaduData
import com.example.model.CarCategory
import com.example.ui.components.CarSelectionCard
import com.example.ui.components.EstimatedFareCard
import com.example.ui.components.TamilNaduMapView
import com.example.ui.components.TripTypeSelector
import com.example.ui.theme.EmeraldConfirm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.NavyDeepSlate
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.PearlWhite
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftIceSurface
import com.example.viewmodel.BookingViewModel
import com.example.viewmodel.DriveBeeUiState

@Composable
fun BookingScreen(
    uiState: DriveBeeUiState,
    viewModel: BookingViewModel,
    onExpandMap: () -> Unit,
    onOpenRewards: () -> Unit,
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

    fun triggerGpsPickup() {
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
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ₹5 Download Referral Banner if unclaimed
            if (!uiState.referralWallet.downloadBonusClaimed) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldSoftBg,
                    border = BorderStroke(1.dp, EmeraldConfirm.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = EmeraldConfirm
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Claim ₹5 Download Referral Reward",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyMidnight
                                )
                                Text(
                                    text = "Plus earn ₹10 per customer referral",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyDeepSlate
                                )
                            }
                        }
                        TextButton(
                            onClick = { viewModel.claimDownloadBonus() },
                            modifier = Modifier.testTag("claim_download_bonus_button")
                        ) {
                            Text("Claim ₹5", color = EmeraldConfirm)
                        }
                    }
                }
            }

            // Trip Type (Local / Outstation)
            TripTypeSelector(
                selectedTripType = uiState.tripType,
                selectedOutstationMode = uiState.outstationMode,
                onTripTypeSelected = viewModel::onTripTypeSelected,
                onOutstationModeSelected = viewModel::onOutstationModeSelected
            )

            // Interactive Tamil Nadu Route Map Preview
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SilverMetallic)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Tamil Nadu Route Map",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyMidnight
                            )
                            Text(
                                text = "Live OpenStreetMap & GPS • No API Key Required",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        }
                        OutlinedButton(
                            onClick = onExpandMap,
                            border = BorderStroke(1.dp, NavyMidnight),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("expand_map_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInFull,
                                contentDescription = "Expand Map",
                                tint = NavyMidnight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Full Map", color = NavyMidnight, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TamilNaduMapView(
                        pickupLat = uiState.pickupLat,
                        pickupLng = uiState.pickupLng,
                        pickupLabel = uiState.pickupText,
                        dropLat = uiState.dropLat,
                        dropLng = uiState.dropLng,
                        dropLabel = uiState.dropText,
                        currentGpsLat = uiState.currentGpsLat,
                        currentGpsLng = uiState.currentGpsLng,
                        interactive = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .testTag("map_preview_card")
                    )
                }
            }

            // Customer Details & Route Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SilverMetallic),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Customer & Trip Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyMidnight
                    )

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyMidnight,
                        unfocusedBorderColor = SilverMetallic,
                        focusedLabelColor = NavyMidnight,
                        cursorColor = NavyMidnight,
                        focusedContainerColor = PearlWhite,
                        unfocusedContainerColor = PearlWhite
                    )

                    OutlinedTextField(
                        value = uiState.customerName,
                        onValueChange = viewModel::onCustomerNameChange,
                        label = { Text("Customer Name") },
                        placeholder = { Text("e.g., Arjun Ramanathan") },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = NavyMidnight)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_name_input")
                    )

                    OutlinedTextField(
                        value = uiState.mobileNumber,
                        onValueChange = viewModel::onMobileNumberChange,
                        label = { Text("Mobile Number") },
                        placeholder = { Text("10-digit mobile number") },
                        prefix = { Text("+91 ", color = NavyMidnight) },
                        leadingIcon = {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = NavyMidnight)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_mobile_input")
                    )

                    // Pickup Location + GPS Button
                    OutlinedTextField(
                        value = uiState.pickupText,
                        onValueChange = viewModel::onPickupTextChange,
                        label = { Text("Pickup Location (Tamil Nadu)") },
                        leadingIcon = {
                            Icon(Icons.Filled.TripOrigin, contentDescription = null, tint = EmeraldConfirm)
                        },
                        trailingIcon = {
                            if (uiState.isFetchingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = NavyMidnight
                                )
                            } else {
                                TextButton(
                                    onClick = { triggerGpsPickup() },
                                    modifier = Modifier.testTag("use_gps_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = "Use Current GPS Location",
                                        tint = NavyMidnight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("GPS", color = NavyMidnight, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pickup_input")
                    )

                    // Quick Tamil Nadu Pickup Hubs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TamilNaduData.popularHubs.take(6).forEach { hub ->
                            val selected = uiState.pickupText == hub.name
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.selectPickupHub(hub) },
                                label = { Text(hub.name, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyMidnight,
                                    selectedLabelColor = PureWhite,
                                    containerColor = SoftIceSurface,
                                    labelColor = NavyMidnight
                                )
                            )
                        }
                    }

                    // Drop Location
                    OutlinedTextField(
                        value = uiState.dropText,
                        onValueChange = viewModel::onDropTextChange,
                        label = { Text("Drop Location (Tamil Nadu)") },
                        leadingIcon = {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = ErrorCrimson)
                        },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drop_input")
                    )

                    // Quick Tamil Nadu Drop Hubs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TamilNaduData.popularHubs.drop(5).take(7).forEach { hub ->
                            val selected = uiState.dropText == hub.name
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.selectDropHub(hub) },
                                label = { Text(hub.name, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyMidnight,
                                    selectedLabelColor = PureWhite,
                                    containerColor = SoftIceSurface,
                                    labelColor = NavyMidnight
                                )
                            )
                        }
                    }

                    // Distance in KM
                    OutlinedTextField(
                        value = uiState.distanceKmText,
                        onValueChange = viewModel::onDistanceKmChange,
                        label = { Text("Distance in KM") },
                        placeholder = { Text("Enter distance in KM") },
                        suffix = { Text("KM", color = NavyDeepSlate) },
                        leadingIcon = {
                            Icon(Icons.Filled.Route, contentDescription = null, tint = NavyMidnight)
                        },
                        supportingText = {
                            Text(
                                "Auto-estimated from pickup & drop pins; editable for exact odometer distance.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("distance_km_input")
                    )
                }
            }

            // Select Your Car
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select Your Car",
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyMidnight
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(CarCategory.entries) { car ->
                        CarSelectionCard(
                            car = car,
                            tripType = uiState.tripType,
                            outstationMode = uiState.outstationMode,
                            isSelected = car == uiState.selectedCar,
                            onSelect = { viewModel.onCarSelected(car) }
                        )
                    }
                }
            }

            // Customer Referral Code & Wallet Redemption
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SilverMetallic)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Referral Code Tracking",
                                style = MaterialTheme.typography.titleSmall,
                                color = NavyMidnight
                            )
                            Text(
                                text = "Tracks ₹10 customer referral reward on this booking",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        }
                        TextButton(onClick = onOpenRewards) {
                            Text("Rewards", color = NavyMidnight)
                        }
                    }

                    OutlinedTextField(
                        value = uiState.referralCodeInput,
                        onValueChange = viewModel::onReferralCodeChange,
                        label = { Text("Referral Code (Optional)") },
                        placeholder = { Text("e.g., DBEE-TN05") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("referral_code_input")
                    )

                    if (uiState.referralWallet.walletBalanceInr > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftIceSurface,
                            border = BorderStroke(1.dp, SilverHairline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Redeem Wallet Credit (₹${uiState.referralWallet.walletBalanceInr})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyMidnight
                                    )
                                    Text(
                                        text = "Apply referral earnings to this trip",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyDeepSlate
                                    )
                                }
                                Switch(
                                    checked = uiState.redeemWalletCredit,
                                    onCheckedChange = viewModel::onToggleRedeemWallet,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = NavyMidnight
                                    ),
                                    modifier = Modifier.testTag("redeem_wallet_switch")
                                )
                            }
                        }
                    }
                }
            }

            // Estimated Trip Price
            EstimatedFareCard(
                fare = uiState.fareBreakdown,
                car = uiState.selectedCar
            )

            // Validation Error Banner
            if (!uiState.validationError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ErrorCrimson.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, ErrorCrimson)
                ) {
                    Text(
                        text = uiState.validationError,
                        color = ErrorCrimson,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            // Book Now Primary CTA
            Button(
                onClick = { viewModel.submitBooking() },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyMidnight,
                    contentColor = PureWhite
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("book_now_button")
            ) {
                Text(
                    text = "Book Now • ₹${uiState.fareBreakdown.totalFareInr}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
