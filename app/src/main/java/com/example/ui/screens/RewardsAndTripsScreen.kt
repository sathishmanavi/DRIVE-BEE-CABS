package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.TamilNaduData
import com.example.data.WhatsAppHelper
import com.example.model.BookingRecord
import com.example.ui.theme.EmeraldConfirm
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.NavyDeepSlate
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverHairline
import com.example.ui.theme.SilverMetallic
import com.example.ui.theme.SilverMuted
import com.example.ui.theme.SoftIceSurface
import com.example.ui.theme.WhatsAppGreen
import com.example.viewmodel.BookingViewModel
import com.example.viewmodel.DriveBeeUiState
import java.util.Locale

@Composable
fun RewardsAndTripsScreen(
    uiState: DriveBeeUiState,
    viewModel: BookingViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wallet = uiState.referralWallet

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
            // Referral Wallet Hero Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NavyMidnight),
                border = BorderStroke(1.5.dp, SilverMetallic)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "REFERRAL WALLET BALANCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SilverMetallic
                            )
                            Text(
                                text = "₹${wallet.walletBalanceInr}",
                                style = MaterialTheme.typography.displaySmall,
                                color = PureWhite,
                                modifier = Modifier.testTag("wallet_balance_text")
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SilverMetallic.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "YOUR CODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SilverMetallic
                                )
                                Text(
                                    text = wallet.userReferralCode,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    Text(
                        text = "Earn ₹${TamilNaduData.DOWNLOAD_REFERRAL_REWARD_INR} on app download & ₹${TamilNaduData.CUSTOMER_REFERRAL_REWARD_INR} per customer referral. Every booking tracks its referral code.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMetallic
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("Referral Code", wallet.userReferralCode)
                                )
                                Toast.makeText(
                                    context,
                                    "Copied ${wallet.userReferralCode}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            border = BorderStroke(1.dp, SilverMetallic),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_referral_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Code", color = PureWhite)
                        }

                        Button(
                            onClick = {
                                WhatsAppHelper.shareReferralOnWhatsApp(context, wallet.userReferralCode)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_referral_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Invite Friends")
                        }
                    }
                }
            }

            // Reward Tiers: ₹5 Download + ₹10 Customer Referral
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SilverMetallic),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (wallet.downloadBonusClaimed) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.CardGiftcard
                            },
                            contentDescription = null,
                            tint = EmeraldConfirm
                        )
                        Text(
                            text = "₹5 Download Reward",
                            style = MaterialTheme.typography.titleSmall,
                            color = NavyMidnight
                        )
                        Text(
                            text = if (wallet.downloadBonusClaimed) {
                                "₹5 credited to wallet"
                            } else {
                                "Unlock ₹5 welcome credit"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMuted
                        )
                        Button(
                            onClick = { viewModel.claimDownloadBonus() },
                            enabled = !wallet.downloadBonusClaimed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyMidnight,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("rewards_claim_5_button")
                        ) {
                            Text(if (wallet.downloadBonusClaimed) "Claimed" else "Claim ₹5")
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SilverMetallic),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GroupAdd,
                            contentDescription = null,
                            tint = NavyMidnight
                        )
                        Text(
                            text = "₹10 Customer Referral",
                            style = MaterialTheme.typography.titleSmall,
                            color = NavyMidnight
                        )
                        Text(
                            text = "${wallet.customerReferralsCount} referrals • ₹${wallet.customerReferralsCount * 10} earned",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMuted
                        )
                        Button(
                            onClick = { viewModel.recordFriendReferralReward() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyDeepSlate,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("record_10_referral_button")
                        ) {
                            Text("Credit +₹10")
                        }
                    }
                }
            }

            // Tracked Bookings & Referral Ledger
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SilverMetallic)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = NavyMidnight
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Bookings & Referral Tracking",
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyMidnight
                            )
                            Text(
                                text = "Every booking logs referral code & WhatsApp receipt",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverMuted
                            )
                        }
                    }

                    if (uiState.bookingHistory.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftIceSurface,
                            border = BorderStroke(1.dp, SilverHairline)
                        ) {
                            Text(
                                text = "No bookings yet. Book your first ride on the Book Ride tab to track referral rewards and dispatch via WhatsApp.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyDeepSlate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            )
                        }
                    } else {
                        uiState.bookingHistory.forEach { booking ->
                            BookingHistoryCard(
                                booking = booking,
                                onResendWhatsApp = {
                                    WhatsAppHelper.sendBookingToWhatsApp(context, booking)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BookingHistoryCard(
    booking: BookingRecord,
    onResendWhatsApp: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SoftIceSurface,
        border = BorderStroke(1.dp, SilverHairline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${booking.bookingId} • ${booking.tripType.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyMidnight
                )
                Text(
                    text = "₹${booking.estimatedFareInr}",
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyMidnight
                )
            }
            Text(
                text = "${booking.customerName} (+91 ${booking.mobileNumber})",
                style = MaterialTheme.typography.bodySmall,
                color = NavyDeepSlate
            )
            Text(
                text = "${booking.pickupLocation} → ${booking.dropLocation} (${String.format(Locale.US, "%.1f", booking.distanceKm)} km)",
                style = MaterialTheme.typography.bodySmall,
                color = NavyMidnight
            )
            HorizontalDivider(color = SilverHairline)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (booking.referralCodeTracked.isNotBlank()) {
                            "Ref: ${booking.referralCodeTracked} (+₹${booking.customerReferralRewardEarnedInr})"
                        } else {
                            "Ref: None tracked"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (booking.referralCodeTracked.isNotBlank()) EmeraldConfirm else SilverMuted
                    )
                    Text(
                        text = booking.createdAtDisplay,
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverMuted
                    )
                }

                Surface(
                    onClick = onResendWhatsApp,
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldSoftBg,
                    border = BorderStroke(1.dp, EmeraldConfirm.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Send WhatsApp",
                            tint = WhatsAppGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "WhatsApp",
                            style = MaterialTheme.typography.labelMedium,
                            color = WhatsAppGreen
                        )
                    }
                }
            }
        }
    }
}
