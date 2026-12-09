package com.electra.core.features.stationsearch.domain.usecase

import com.electra.core.features.stationsearch.domain.model.ChargingSpeedTier
import com.electra.core.features.stationsearch.domain.model.ChargingStation
import com.electra.core.features.stationsearch.domain.model.StationSearchFilters
import com.electra.core.features.stationsearch.domain.model.StationSortOption
import com.electra.core.features.stationsearch.domain.repository.StationRepository

internal class SearchStationsUseCaseImpl(
    private val repository: StationRepository,
) : SearchStationsUseCase {

    override suspend fun execute(
        filters: StationSearchFilters,
        sortOption: StationSortOption,
    ): List<ChargingStation> {
        val stations = repository.fetchStations()
        val filtered = stations.filter { station -> matches(station, filters) }
        return sort(filtered, sortOption)
    }

    private fun matches(station: ChargingStation, filters: StationSearchFilters): Boolean {
        if (filters.onlyAvailable && !station.hasAvailableConnectors) return false
        if (filters.electraOnly && !station.isElectra) return false
        if (filters.fastOnly && station.maxPowerKw < ChargingSpeedTier.FAST.minPowerKw) return false

        val minPower = filters.minSpeedTier.minPowerKw
        val maxPower = filters.maxSpeedTier.maxPowerKw
        if (station.maxPowerKw < minPower) return false
        if (maxPower != null && station.maxPowerKw > maxPower) return false

        if (filters.acceptedPayments.isNotEmpty()) {
            val hasMatchingPayment = filters.acceptedPayments.any { it in station.acceptedPayments }
            if (!hasMatchingPayment) return false
        }

        return true
    }

    private fun sort(
        stations: List<ChargingStation>,
        sortOption: StationSortOption,
    ): List<ChargingStation> = when (sortOption) {
        StationSortOption.BEST -> stations.sortedWith(
            compareByDescending<ChargingStation> { it.isRecommended }
                .thenByDescending { it.hasAvailableConnectors }
                .thenBy { it.pricePerKwhEur }
                .thenByDescending { it.reliabilityPercent }
        )

        StationSortOption.CHEAPEST -> stations.sortedWith(
            compareBy<ChargingStation> { it.pricePerKwhEur }
                .thenBy { it.travelTimeMinutes }
        )

        StationSortOption.NEAREST -> stations.sortedWith(
            compareBy<ChargingStation> { it.travelTimeMinutes }
                .thenBy { it.distanceKm }
        )
    }
}
