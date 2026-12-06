package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BookingRecord
import com.example.model.CarCategory
import com.example.model.FareBreakdown
import com.example.model.OutstationMode
import com.example.model.TripType
import com.example.ui.theme.EmeraldConfirm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeepSlate
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.NavyRoyal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SilverPlatinum
import com.example.ui.theme.SoftIceSurface
import com.example.ui.theme.WhatsAppGreen
import java.util.Locale

@Composable
fun DriveBeeHeader(
    walletBalanceInr: Int,
    onWalletClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(NavyMidnight, NavyRoyal, NavyDeepSlate)
                )
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.12f))
                        .border(1.5.dp, SilverMetallic, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.DirectionsCar,
                        contentDescription = "Drive Bee Cabs Emblem",
                        tint = PureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "DRIVE BEE CABS",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Tamil Nadu • Executive Mobility",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic
                    )
                }
            }

            Surface(
                onClick = onWalletClick,
                color = PureWhite.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("header_wallet_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "Referral Wallet",
                        tint = SilverPlatinum,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "₹$walletBalanceInr",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
fun TripTypeSelector(
    selectedTripType: TripType,
    selectedOutstationMode: OutstationMode,
    onTripTypeSelected: (TripType) -> Unit,
    onOutstationModeSelected: (OutstationMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SoftIceSurface)
                .border(1.dp, SilverHairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TripType.entries.forEach { type ->
                val isSelected = type == selectedTripType
                Surface(
                    onClick = { onTripTypeSelected(type) },
                    shape = RoundedCornerShape(11.dp),
                    color = if (isSelected) NavyMidnight else PureWhite.copy(alpha = 0f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trip_type_${type.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) PureWhite else NavyMidnight
                        )
                        Text(
                            text = type.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) SilverMetallic else SilverMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (selectedTripType == TripType.OUTSTATION) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutstationMode.entries.forEach { mode ->
                    val selected = mode == selectedOutstationMode
                    Surface(
                        onClick = { onOutstationModeSelected(mode) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) NavyRoyal else PureWhite,
                        border = BorderStroke(
                            1.dp,
                            if (selected) NavyMidnight else SilverMetallic
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("outstation_mode_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) PureWhite else NavyMidnight,
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CarSelectionCard(
    car: CarCategory,
    tripType: TripType,
    outstationMode: OutstationMode,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ratePerKm = when (tripType) {
        TripType.LOCAL -> car.localRatePerKmInr
        TripType.OUTSTATION -> if (outstationMode == OutstationMode.ONE_WAY) {
            car.outstationOneWayPerKmInr
        } else {
            car.outstationRoundTripPerKmInr
        }
    }

    Card(
        modifier = modifier
            .width(196.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("car_card_${car.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) NavyMidnight else PureWhite
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) SilverPlatinum else SilverMetallic
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) PureWhite.copy(alpha = 0.14f) else SoftIceSurface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.DirectionsCar,
                        contentDescription = car.displayName,
                        tint = if (isSelected) PureWhite else NavyMidnight
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) PureWhite else NavyMidnight
                ) {
                    Text(
                        text = "₹$ratePerKm/km",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) NavyMidnight else PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = car.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) PureWhite else NavyMidnight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = car.exampleModels,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) SilverMetallic else SilverMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = if (isSelected) SilverPlatinum else NavyDeepSlate,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${car.seats} Seats",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) SilverPlatinum else NavyDeepSlate
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Luggage,
                        contentDescription = null,
                        tint = if (isSelected) SilverPlatinum else NavyDeepSlate,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${car.luggageBags} Bags",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) SilverPlatinum else NavyDeepSlate
                    )
                }
            }
        }
    }
}

@Composable
fun EstimatedFareCard(
    fare: FareBreakdown,
    car: CarCategory,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMidnight),
        border = BorderStroke(1.5.dp, SilverMetallic)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ESTIMATED TRIP PRICE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverMetallic
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "₹${fare.totalFareInr}",
                        style = MaterialTheme.typography.displaySmall,
                        color = PureWhite,
                        modifier = Modifier.testTag("estimated_fare_value")
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureWhite.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Text(
                        text = car.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = NavyBorder)
            Spacer(modifier = Modifier.height(10.dp))

            if (fare.baseFareInr > 0) {
                FareLineRow("Base Fare (${car.localIncludedKm} km included)", "₹${fare.baseFareInr}")
            }
            FareLineRow(
                "Distance Charge (${String.format(Locale.US, "%.1f", fare.billedKm)} km × ₹${fare.ratePerKmInr})",
                "₹${fare.distanceFareInr}"
            )
            if (fare.driverBattaInr > 0) {
                FareLineRow("Outstation Driver Allowance", "₹${fare.driverBattaInr}")
            }
            if (fare.referralDiscountInr > 0) {
                FareLineRow("Referral Wallet Credit", "-₹${fare.referralDiscountInr}", isDiscount = true)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = fare.billingNote,
                style = MaterialTheme.typography.bodySmall,
                color = SilverMetallic
            )
        }
    }
}

@Composable
private fun FareLineRow(
    label: String,
    amount: String,
    isDiscount: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDiscount) EmeraldSoftBg else SilverMetallic,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isDiscount) EmeraldConfirm else PureWhite
        )
    }
}

@Composable
fun BookingConfirmationDialog(
    booking: BookingRecord,
    onSendWhatsApp: () -> Unit,
    onOpenMapRoute: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Booking Confirmed",
                    tint = EmeraldConfirm,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Booking Confirmed",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyMidnight
                    )
                    Text(
                        text = "${booking.bookingId} • ${booking.createdAtDisplay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyDeepSlate
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftIceSurface,
                    border = BorderStroke(1.dp, SilverHairline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${booking.customerName} (+91 ${booking.mobileNumber})",
                            style = MaterialTheme.typography.titleSmall,
                            color = NavyMidnight
                        )
                        Text(
                            text = "${booking.pickupLocation} → ${booking.dropLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyDeepSlate
                        )
                        Text(
                            text = "${booking.carCategory.displayName} • ${String.format(Locale.US, "%.1f", booking.distanceKm)} km • ₹${booking.estimatedFareInr}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyMidnight
                        )
                        Text(
                            text = "Unit Ready: ${booking.assignedDriverName} (${booking.assignedVehiclePlate})",
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyDeepSlate
                        )
                        if (booking.referralCodeTracked.isNotBlank()) {
                            Text(
                                text = "Referral Tracked: ${booking.referralCodeTracked} (+₹${booking.customerReferralRewardEarnedInr} reward)",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldConfirm
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSendWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_whatsapp_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Booking via WhatsApp")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenMapRoute,
                        border = BorderStroke(1.dp, NavyMidnight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = NavyMidnight,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Route Map", color = NavyMidnight)
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, SilverMetallic),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Done", color = NavyDeepSlate)
                    }
                }
            }
        }
    )
}
