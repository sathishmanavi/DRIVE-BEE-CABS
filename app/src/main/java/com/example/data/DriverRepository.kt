package com.example.data

import com.example.model.CarCategory
import com.example.model.DriverProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Abstraction designed for future multi-driver dispatch backend integration
 * (e.g., Firestore / REST live driver telemetry and assignment).
 */
interface DriverRepository {
    fun observeDrivers(): Flow<List<DriverProfile>>
    fun findBestAvailableDriver(carCategory: CarCategory, pickupText: String): DriverProfile?
}

class LocalDriverRepository : DriverRepository {
    private val driversFlow = MutableStateFlow(TamilNaduData.initialDriverFleet)

    override fun observeDrivers(): Flow<List<DriverProfile>> = driversFlow

    override fun findBestAvailableDriver(carCategory: CarCategory, pickupText: String): DriverProfile? {
        val drivers = driversFlow.value.filter { it.isAvailable }
        val districtMatch = drivers.firstOrNull {
            it.carCategory == carCategory && pickupText.contains(it.district, ignoreCase = true)
        }
        return districtMatch
            ?: drivers.firstOrNull { it.carCategory == carCategory }
            ?: drivers.firstOrNull()
    }

    fun filterByCategory(category: CarCategory?): Flow<List<DriverProfile>> {
        return driversFlow.map { list ->
            if (category == null) list else list.filter { it.carCategory == category }
        }
    }
}
