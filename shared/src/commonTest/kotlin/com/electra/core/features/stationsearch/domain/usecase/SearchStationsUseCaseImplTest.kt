package com.electra.core.features.stationsearch.domain.usecase

import com.electra.core.features.stationsearch.domain.model.ChargingSpeedTier
import com.electra.core.features.stationsearch.domain.model.ChargingStation
import com.electra.core.features.stationsearch.domain.model.PaymentMethod
import com.electra.core.features.stationsearch.domain.model.StationSearchFilters
import com.electra.core.features.stationsearch.domain.model.StationSortOption
import com.electra.core.features.stationsearch.domain.repository.StationRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchStationsUseCaseImplTest {

    private class FakeStationRepository(
        private val stations: List<ChargingStation>,
    ) : StationRepository {
        override suspend fun fetchStations(): List<ChargingStation> = stations
    }

    private val sampleStations = listOf(
        ChargingStation(
            id = "s1",
            name = "Electra Ultra",
            operatorName = "Electra",
            isElectra = true,
            isRecommended = true,
            pricePerKwhEur = 0.44,
            travelTimeMinutes = 8,
            distanceKm = 5.0,
            maxPowerKw = 300,
            reliabilityPercent = 96,
            availableConnectors = 4,
            totalConnectors = 6,
            acceptedPayments = setOf(PaymentMethod.APP, PaymentMethod.AUTOCHARGE),
        ),
        ChargingStation(
            id = "s2",
            name = "Partner Cheap",
            operatorName = "Izivia",
            isElectra = false,
            isRecommended = false,
            pricePerKwhEur = 0.30,
            travelTimeMinutes = 5,
            distanceKm = 2.5,
            maxPowerKw = 380,
            reliabilityPercent = 85,
            availableConnectors = 6,
            totalConnectors = 6,
            acceptedPayments = setOf(PaymentMethod.CREDIT_CARD),
        ),
        ChargingStation(
            id = "s3",
            name = "Electra Slow Full",
            operatorName = "Electra",
            isElectra = true,
            isRecommended = false,
            pricePerKwhEur = 0.39,
            travelTimeMinutes = 4,
            distanceKm = 2.0,
            maxPowerKw = 22,
            reliabilityPercent = 90,
            availableConnectors = 0,
            totalConnectors = 4,
            acceptedPayments = setOf(PaymentMethod.APP),
        ),
    )

    // Verifies that availability, operator, speed tier, and payment filters narrow down matching stations.
    @Test
    fun filtersStationsByCriteria() = runTest {
        val useCase = SearchStationsUseCaseImpl(FakeStationRepository(sampleStations))

        val results = useCase.execute(
            filters = StationSearchFilters(
                onlyAvailable = true,
                electraOnly = true,
                minSpeedTier = ChargingSpeedTier.FAST,
                maxSpeedTier = ChargingSpeedTier.ULTRA_FAST,
                acceptedPayments = setOf(PaymentMethod.AUTOCHARGE),
            ),
            sortOption = StationSortOption.BEST,
        )

        assertEquals(listOf("s1"), results.map { it.id })
    }

    // Verifies that stations are ordered properly according to BEST, CHEAPEST, and NEAREST sort options.
    @Test
    fun sortsStationsBySelectedOption() = runTest {
        val useCase = SearchStationsUseCaseImpl(FakeStationRepository(sampleStations))

        val best = useCase.execute(StationSearchFilters(), StationSortOption.BEST)
        val cheapest = useCase.execute(StationSearchFilters(), StationSortOption.CHEAPEST)
        val nearest = useCase.execute(StationSearchFilters(), StationSortOption.NEAREST)

        assertEquals("s1", best.first().id)
        assertEquals("s2", cheapest.first().id)
        assertEquals("s3", nearest.first().id)
        assertTrue(cheapest.zipWithNext().all { (a, b) -> a.pricePerKwhEur <= b.pricePerKwhEur })
    }
}
