package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BookingRecord
import com.example.model.ReferralWalletState
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.driveBeeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "drive_bee_cabs_prefs"
)

class DriveBeePreferencesRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val bookingListType = Types.newParameterizedType(
        List::class.java,
        BookingRecord::class.java
    )
    private val bookingListAdapter = moshi.adapter<List<BookingRecord>>(bookingListType)

    private object Keys {
        val USER_REFERRAL_CODE = stringPreferencesKey("user_referral_code")
        val WALLET_BALANCE_INR = intPreferencesKey("wallet_balance_inr")
        val DOWNLOAD_BONUS_CLAIMED = booleanPreferencesKey("download_bonus_claimed")
        val CUSTOMER_REFERRALS_COUNT = intPreferencesKey("customer_referrals_count")
        val TOTAL_REFERRAL_EARNED_INR = intPreferencesKey("total_referral_earned_inr")
        val BOOKING_HISTORY_JSON = stringPreferencesKey("booking_history_json")
        val LAST_CUSTOMER_NAME = stringPreferencesKey("last_customer_name")
        val LAST_CUSTOMER_MOBILE = stringPreferencesKey("last_customer_mobile")
    }

    val referralWalletFlow: Flow<ReferralWalletState> = context.driveBeeDataStore.data.map { prefs ->
        ReferralWalletState(
            userReferralCode = prefs[Keys.USER_REFERRAL_CODE] ?: "DBEE-TN05",
            walletBalanceInr = prefs[Keys.WALLET_BALANCE_INR] ?: 0,
            downloadBonusClaimed = prefs[Keys.DOWNLOAD_BONUS_CLAIMED] ?: false,
            customerReferralsCount = prefs[Keys.CUSTOMER_REFERRALS_COUNT] ?: 0,
            totalReferralRewardsEarnedInr = prefs[Keys.TOTAL_REFERRAL_EARNED_INR] ?: 0
        )
    }

    val bookingsFlow: Flow<List<BookingRecord>> = context.driveBeeDataStore.data.map { prefs ->
        val raw = prefs[Keys.BOOKING_HISTORY_JSON] ?: return@map emptyList()
        runCatching { bookingListAdapter.fromJson(raw) ?: emptyList() }
            .getOrDefault(emptyList())
    }

    val savedProfileFlow: Flow<Pair<String, String>> = context.driveBeeDataStore.data.map { prefs ->
        Pair(
            prefs[Keys.LAST_CUSTOMER_NAME] ?: "",
            prefs[Keys.LAST_CUSTOMER_MOBILE] ?: ""
        )
    }

    suspend fun claimDownloadReferralBonus(): Boolean {
        var claimedNow = false
        context.driveBeeDataStore.edit { prefs ->
            val alreadyClaimed = prefs[Keys.DOWNLOAD_BONUS_CLAIMED] ?: false
            if (!alreadyClaimed) {
                prefs[Keys.DOWNLOAD_BONUS_CLAIMED] = true
                val reward = TamilNaduData.DOWNLOAD_REFERRAL_REWARD_INR
                prefs[Keys.WALLET_BALANCE_INR] = (prefs[Keys.WALLET_BALANCE_INR] ?: 0) + reward
                prefs[Keys.TOTAL_REFERRAL_EARNED_INR] =
                    (prefs[Keys.TOTAL_REFERRAL_EARNED_INR] ?: 0) + reward
                claimedNow = true
            }
        }
        return claimedNow
    }

    suspend fun recordCustomerReferralReward(customReferralCode: String) {
        context.driveBeeDataStore.edit { prefs ->
            val reward = TamilNaduData.CUSTOMER_REFERRAL_REWARD_INR
            prefs[Keys.WALLET_BALANCE_INR] = (prefs[Keys.WALLET_BALANCE_INR] ?: 0) + reward
            prefs[Keys.CUSTOMER_REFERRALS_COUNT] = (prefs[Keys.CUSTOMER_REFERRALS_COUNT] ?: 0) + 1
            prefs[Keys.TOTAL_REFERRAL_EARNED_INR] =
                (prefs[Keys.TOTAL_REFERRAL_EARNED_INR] ?: 0) + reward
            if (prefs[Keys.USER_REFERRAL_CODE].isNullOrBlank() && customReferralCode.isNotBlank()) {
                prefs[Keys.USER_REFERRAL_CODE] = customReferralCode
            }
        }
    }

    suspend fun saveBookingAndUpdateWallet(
        booking: BookingRecord,
        walletCreditSpentInr: Int,
        customerReferralRewardEarnedInr: Int
    ) {
        context.driveBeeDataStore.edit { prefs ->
            prefs[Keys.LAST_CUSTOMER_NAME] = booking.customerName
            prefs[Keys.LAST_CUSTOMER_MOBILE] = booking.mobileNumber

            val currentBalance = prefs[Keys.WALLET_BALANCE_INR] ?: 0
            val updatedBalance = (currentBalance - walletCreditSpentInr + customerReferralRewardEarnedInr)
                .coerceAtLeast(0)
            prefs[Keys.WALLET_BALANCE_INR] = updatedBalance

            if (customerReferralRewardEarnedInr > 0) {
                prefs[Keys.CUSTOMER_REFERRALS_COUNT] =
                    (prefs[Keys.CUSTOMER_REFERRALS_COUNT] ?: 0) + 1
                prefs[Keys.TOTAL_REFERRAL_EARNED_INR] =
                    (prefs[Keys.TOTAL_REFERRAL_EARNED_INR] ?: 0) + customerReferralRewardEarnedInr
            }

            val existing = prefs[Keys.BOOKING_HISTORY_JSON]?.let { raw ->
                runCatching { bookingListAdapter.fromJson(raw) }.getOrNull()
            } ?: emptyList()

            val updatedList = (listOf(booking) + existing).take(40)
            prefs[Keys.BOOKING_HISTORY_JSON] = bookingListAdapter.toJson(updatedList)
        }
    }
}
