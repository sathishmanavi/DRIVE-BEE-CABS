package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CarCategory
import com.example.model.DriverProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldConfirm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.NavyDeepSlate
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.NavyRoyal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftIceSurface
import com.example.viewmodel.DriveBeeUiState

@Composable
fun TariffScreen(
    uiState: DriveBeeUiState,
    onSelectCarAndBook: (CarCategory) -> Unit,
    modifier: Modifier = Modifier
) {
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
            // Hero Tariff Banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyMidnight),
                border = BorderStroke(1.5.dp, SilverMetallic)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "TAMIL NADU TAXI PRICE LIST",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverMetallic
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Transparent Local & Outstation Tariffs",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "All-Tamil Nadu coverage including Chennai, Coimbatore, Madurai, Trichy, Salem, Ooty & Kanyakumari. Toll, parking & state permit as actuals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic
                    )
                }
            }

            // Car Price List Cards
            CarCategory.entries.forEach { car ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SilverMetallic),
                    modifier = Modifier.testTag("tariff_card_${car.id}")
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NavyMidnight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DirectionsCar,
                                        contentDescription = car.displayName,
                                        tint = PureWhite
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = car.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NavyMidnight
                                    )
                                    Text(
                                        text = "${car.exampleModels} • ${car.seats} Seats",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SilverMuted
                                    )
                                }
                            }

                            Button(
                                onClick = { onSelectCarAndBook(car) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyRoyal,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text("Book", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        HorizontalDivider(color = SilverHairline)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftIceSurface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "LOCAL RIDES",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyDeepSlate
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "₹${car.localBaseFareInr} Base (${car.localIncludedKm} km)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NavyMidnight
                                    )
                                    Text(
                                        text = "₹${car.localRatePerKmInr}/km extra",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyDeepSlate
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftIceSurface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "OUTSTATION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyDeepSlate
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "₹${car.outstationOneWayPerKmInr}/km One-Way",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NavyMidnight
                                    )
                                    Text(
                                        text = "₹${car.outstationRoundTripPerKmInr}/km Round • ₹${car.outstationDriverBattaInr} Batta",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyDeepSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Multi-Driver Fleet Architecture Section
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SilverMetallic)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = NavyMidnight
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Multi-Driver Dispatch Network",
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyMidnight
                            )
                            Text(
                                text = "Modular DriverRepository architecture ready for multi-driver Tamil Nadu expansion",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        }
                    }

                    uiState.driverFleet.forEach { driver ->
                        DriverRowCard(driver = driver)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DriverRowCard(driver: DriverProfile) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SoftIceSurface,
        border = BorderStroke(1.dp, SilverHairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(NavyMidnight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = driver.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyMidnight
                    )
                    Text(
                        text = "${driver.vehicleModel} • ${driver.registrationNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyDeepSlate
                    )
                    Text(
                        text = "${driver.district} Hub • ${driver.completedTrips} trips",
                        style = MaterialTheme.typography.labelSmall,
                        color = SilverMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldSoftBg
                ) {
                    Text(
                        text = if (driver.isAvailable) "Ready" else "On Trip",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldConfirm,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${driver.rating}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyMidnight
                    )
                }
            }
        }
    }
}
