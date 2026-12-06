package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DriveBeePreferencesRepository
import com.example.data.FareCalculator
import com.example.data.LocalDriverRepository
import com.example.data.LocationHelper
import com.example.data.TamilNaduData
import com.example.model.BookingRecord
import com.example.model.CarCategory
import com.example.model.DriverProfile
import com.example.model.FareBreakdown
import com.example.model.OutstationMode
import com.example.model.ReferralWalletState
import com.example.model.TamilNaduLocation
import com.example.model.TripType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class MapPinMode {
    PICKUP,
    DROP
}

data class DriveBeeUiState(
    val customerName: String = "",
    val mobileNumber: String = "",
    val pickupText: String = TamilNaduData.popularHubs[0].name,
    val pickupLat: Double = TamilNaduData.popularHubs[0].latitude,
    val pickupLng: Double = TamilNaduData.popularHubs[0].longitude,
    val dropText: String = TamilNaduData.popularHubs[5].name,
    val dropLat: Double = TamilNaduData.popularHubs[5].latitude,
    val dropLng: Double = TamilNaduData.popularHubs[5].longitude,
    val currentGpsLat: Double? = null,
    val currentGpsLng: Double? = null,
    val currentGpsLabel: String? = null,
    val isFetchingGps: Boolean = false,
    val tripType: TripType = TripType.OUTSTATION,
    val outstationMode: OutstationMode = OutstationMode.ONE_WAY,
    val selectedCar: CarCategory = CarCategory.SEDAN,
    val distanceKmText: String = "155.0",
    val referralCodeInput: String = "",
    val redeemWalletCredit: Boolean = false,
    val mapPinMode: MapPinMode = MapPinMode.DROP,
    val fareBreakdown: FareBreakdown = FareCalculator.calculateFare(
        tripType = TripType.OUTSTATION,
        outstationMode = OutstationMode.ONE_WAY,
        carCategory = CarCategory.SEDAN,
        distanceKm = 155.0,
        walletCreditAvailableInr = 0,
        redeemWalletCredit = false
    ),
    val referralWallet: ReferralWalletState = ReferralWalletState(),
    val bookingHistory: List<BookingRecord> = emptyList(),
    val driverFleet: List<DriverProfile> = TamilNaduData.initialDriverFleet,
    val latestConfirmedBooking: BookingRecord? = null,
    val validationError: String? = null,
    val statusBannerMessage: String? = null
)

class BookingViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = DriveBeePreferencesRepository(application.applicationContext)
    private val driverRepository = LocalDriverRepository()

    private val _uiState = MutableStateFlow(DriveBeeUiState())
    val uiState: StateFlow<DriveBeeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.referralWalletFlow.collect { wallet ->
                _uiState.update { state ->
                    val updated = state.copy(referralWallet = wallet)
                    recalculateFare(updated)
                }
            }
        }
        viewModelScope.launch {
            prefsRepo.bookingsFlow.collect { history ->
                _uiState.update { it.copy(bookingHistory = history) }
            }
        }
        viewModelScope.launch {
            prefsRepo.savedProfileFlow.collect { (savedName, savedMobile) ->
                _uiState.update { state ->
                    state.copy(
                        customerName = state.customerName.ifBlank { savedName },
                        mobileNumber = state.mobileNumber.ifBlank { savedMobile }
                    )
                }
            }
        }
        viewModelScope.launch {
            driverRepository.observeDrivers().collect { drivers ->
                _uiState.update { it.copy(driverFleet = drivers) }
            }
        }
    }

    fun onCustomerNameChange(name: String) {
        _uiState.update { it.copy(customerName = name, validationError = null) }
    }

    fun onMobileNumberChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(mobileNumber = digitsOnly, validationError = null) }
    }

    fun onPickupTextChange(text: String) {
        _uiState.update { it.copy(pickupText = text, validationError = null) }
    }

    fun onDropTextChange(text: String) {
        _uiState.update { it.copy(dropText = text, validationError = null) }
    }

    fun selectPickupHub(location: TamilNaduLocation) {
        _uiState.update { state ->
            val estimatedKm = TamilNaduData.estimateRoadDistanceKm(
                location.latitude,
                location.longitude,
                state.dropLat,
                state.dropLng
            )
            val nextTripType = if (estimatedKm > 45.0) TripType.OUTSTATION else state.tripType
            recalculateFare(
                state.copy(
                    pickupText = location.name,
                    pickupLat = location.latitude,
                    pickupLng = location.longitude,
                    distanceKmText = formatKm(estimatedKm),
                    tripType = nextTripType,
                    validationError = null
                )
            )
        }
    }

    fun selectDropHub(location: TamilNaduLocation) {
        _uiState.update { state ->
            val estimatedKm = TamilNaduData.estimateRoadDistanceKm(
                state.pickupLat,
                state.pickupLng,
                location.latitude,
                location.longitude
            )
            val nextTripType = if (estimatedKm > 45.0) TripType.OUTSTATION else state.tripType
            recalculateFare(
                state.copy(
                    dropText = location.name,
                    dropLat = location.latitude,
                    dropLng = location.longitude,
                    distanceKmText = formatKm(estimatedKm),
                    tripType = nextTripType,
                    validationError = null
                )
            )
        }
    }

    fun applyCorridorPreset(preset: TamilNaduData.CorridorPreset) {
        val estimatedKm = TamilNaduData.estimateRoadDistanceKm(
            preset.pickup.latitude,
            preset.pickup.longitude,
            preset.drop.latitude,
            preset.drop.longitude
        )
        _uiState.update { state ->
            recalculateFare(
                state.copy(
                    pickupText = preset.pickup.name,
                    pickupLat = preset.pickup.latitude,
                    pickupLng = preset.pickup.longitude,
                    dropText = preset.drop.name,
                    dropLat = preset.drop.latitude,
                    dropLng = preset.drop.longitude,
                    distanceKmText = formatKm(estimatedKm),
                    tripType = if (preset.isOutstation) TripType.OUTSTATION else TripType.LOCAL,
                    validationError = null,
                    statusBannerMessage = "Route applied: ${preset.title} (${formatKm(estimatedKm)} km)"
                )
            )
        }
    }

    fun setMapPinMode(mode: MapPinMode) {
        _uiState.update { it.copy(mapPinMode = mode) }
    }

    fun onMapCoordinatePicked(context: Context, lat: Double, lng: Double) {
        viewModelScope.launch {
            val address = LocationHelper.reverseGeocodeAddress(context, lat, lng)
            _uiState.update { state ->
                val updated = when (state.mapPinMode) {
                    MapPinMode.PICKUP -> {
                        val km = TamilNaduData.estimateRoadDistanceKm(
                            lat,
                            lng,
                            state.dropLat,
                            state.dropLng
                        )
                        state.copy(
                            pickupText = address,
                            pickupLat = lat,
                            pickupLng = lng,
                            distanceKmText = formatKm(km)
                        )
                    }

                    MapPinMode.DROP -> {
                        val km = TamilNaduData.estimateRoadDistanceKm(
                            state.pickupLat,
                            state.pickupLng,
                            lat,
                            lng
                        )
                        state.copy(
                            dropText = address,
                            dropLat = lat,
                            dropLng = lng,
                            distanceKmText = formatKm(km)
                        )
                    }
                }
                recalculateFare(
                    updated.copy(
                        statusBannerMessage = "${if (state.mapPinMode == MapPinMode.PICKUP) "Pickup" else "Drop"} pinned on map"
                    )
                )
            }
        }
    }

    fun useCurrentGpsAsPickup(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingGps = true, statusBannerMessage = null) }
            val resolved = LocationHelper.fetchCurrentLocation(context)
            if (resolved != null) {
                _uiState.update { state ->
                    val km = TamilNaduData.estimateRoadDistanceKm(
                        resolved.latitude,
                        resolved.longitude,
                        state.dropLat,
                        state.dropLng
                    )
                    recalculateFare(
                        state.copy(
                            isFetchingGps = false,
                            currentGpsLat = resolved.latitude,
                            currentGpsLng = resolved.longitude,
                            currentGpsLabel = resolved.addressLabel,
                            pickupText = resolved.addressLabel,
                            pickupLat = resolved.latitude,
                            pickupLng = resolved.longitude,
                            distanceKmText = formatKm(km),
                            statusBannerMessage = "GPS pickup locked: ${resolved.addressLabel}"
                        )
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isFetchingGps = false,
                        statusBannerMessage = "GPS signal unavailable on device. Please select a Tamil Nadu hub or tap on map."
                    )
                }
            }
        }
    }

    fun onTripTypeSelected(tripType: TripType) {
        _uiState.update { state ->
            recalculateFare(state.copy(tripType = tripType))
        }
    }

    fun onOutstationModeSelected(mode: OutstationMode) {
        _uiState.update { state ->
            recalculateFare(state.copy(outstationMode = mode))
        }
    }

    fun onCarSelected(car: CarCategory) {
        _uiState.update { state ->
            recalculateFare(state.copy(selectedCar = car))
        }
    }

    fun onDistanceKmChange(raw: String) {
        val sanitized = raw.filter { it.isDigit() || it == '.' }
        if (sanitized.count { it == '.' } <= 1) {
            _uiState.update { state ->
                recalculateFare(state.copy(distanceKmText = sanitized, validationError = null))
            }
        }
    }

    fun onReferralCodeChange(code: String) {
        _uiState.update {
            it.copy(
                referralCodeInput = code.uppercase(Locale.US).take(16),
                validationError = null
            )
        }
    }

    fun onToggleRedeemWallet(redeem: Boolean) {
        _uiState.update { state ->
            recalculateFare(state.copy(redeemWalletCredit = redeem))
        }
    }

    fun claimDownloadBonus() {
        viewModelScope.launch {
            val claimed = prefsRepo.claimDownloadReferralBonus()
            _uiState.update {
                it.copy(
                    statusBannerMessage = if (claimed) {
                        "₹${TamilNaduData.DOWNLOAD_REFERRAL_REWARD_INR} Download Referral Reward credited!"
                    } else {
                        "₹${TamilNaduData.DOWNLOAD_REFERRAL_REWARD_INR} Download Bonus already claimed."
                    }
                )
            }
        }
    }

    fun recordFriendReferralReward() {
        viewModelScope.launch {
            prefsRepo.recordCustomerReferralReward(_uiState.value.referralWallet.userReferralCode)
            _uiState.update {
                it.copy(
                    statusBannerMessage = "₹${TamilNaduData.CUSTOMER_REFERRAL_REWARD_INR} Customer Referral Reward added to wallet!"
                )
            }
        }
    }

    fun submitBooking() {
        val state = _uiState.value
        val trimmedName = state.customerName.trim()
        val trimmedMobile = state.mobileNumber.trim()
        val trimmedPickup = state.pickupText.trim()
        val trimmedDrop = state.dropText.trim()
        val km = state.distanceKmText.toDoubleOrNull()

        when {
            trimmedName.length < 2 -> {
                _uiState.update { it.copy(validationError = "Please enter customer name.") }
                return
            }
            trimmedMobile.length != 10 -> {
                _uiState.update { it.copy(validationError = "Please enter a valid 10-digit mobile number.") }
                return
            }
            trimmedPickup.isBlank() -> {
                _uiState.update { it.copy(validationError = "Please enter or pick a pickup location.") }
                return
            }
            trimmedDrop.isBlank() -> {
                _uiState.update { it.copy(validationError = "Please enter or pick a drop location.") }
                return
            }
            km == null || km <= 0.0 -> {
                _uiState.update { it.copy(validationError = "Please enter distance in KM greater than 0.") }
                return
            }
        }

        val assignedDriver = driverRepository.findBestAvailableDriver(state.selectedCar, trimmedPickup)
        val trackedReferral = state.referralCodeInput.trim()
        val earnedReferralReward = if (trackedReferral.length >= 4) {
            TamilNaduData.CUSTOMER_REFERRAL_REWARD_INR
        } else {
            0
        }

        val bookingId = "DBC-${Random.nextInt(1000, 9999)}"
        val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())

        val record = BookingRecord(
            bookingId = bookingId,
            customerName = trimmedName,
            mobileNumber = trimmedMobile,
            pickupLocation = trimmedPickup,
            pickupLat = state.pickupLat,
            pickupLng = state.pickupLng,
            dropLocation = trimmedDrop,
            dropLat = state.dropLat,
            dropLng = state.dropLng,
            tripType = state.tripType,
            outstationMode = state.outstationMode,
            carCategory = state.selectedCar,
            distanceKm = km,
            estimatedFareInr = state.fareBreakdown.totalFareInr,
            referralCodeTracked = trackedReferral,
            referralDiscountAppliedInr = state.fareBreakdown.referralDiscountInr,
            customerReferralRewardEarnedInr = earnedReferralReward,
            assignedDriverName = assignedDriver?.name ?: "Chauffeur Dispatch",
            assignedVehiclePlate = assignedDriver?.registrationNumber ?: "TN 09 DB 0001",
            createdAtDisplay = timestamp
        )

        viewModelScope.launch {
            prefsRepo.saveBookingAndUpdateWallet(
                booking = record,
                walletCreditSpentInr = state.fareBreakdown.referralDiscountInr,
                customerReferralRewardEarnedInr = earnedReferralReward
            )
            _uiState.update {
                recalculateFare(
                    it.copy(
                        latestConfirmedBooking = record,
                        redeemWalletCredit = false,
                        validationError = null,
                        statusBannerMessage = if (earnedReferralReward > 0) {
                            "Booking $bookingId confirmed! ₹$earnedReferralReward referral reward tracked."
                        } else {
                            "Booking $bookingId confirmed!"
                        }
                    )
                )
            }
        }
    }

    fun dismissConfirmedBookingSheet() {
        _uiState.update { it.copy(latestConfirmedBooking = null) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun recalculateFare(state: DriveBeeUiState): DriveBeeUiState {
        val km = state.distanceKmText.toDoubleOrNull() ?: 0.0
        val breakdown = FareCalculator.calculateFare(
            tripType = state.tripType,
            outstationMode = state.outstationMode,
            carCategory = state.selectedCar,
            distanceKm = km,
            walletCreditAvailableInr = state.referralWallet.walletBalanceInr,
            redeemWalletCredit = state.redeemWalletCredit
        )
        return state.copy(fareBreakdown = breakdown)
    }

    private fun formatKm(value: Double): String {
        return String.format(Locale.US, "%.1f", value)
    }
}
