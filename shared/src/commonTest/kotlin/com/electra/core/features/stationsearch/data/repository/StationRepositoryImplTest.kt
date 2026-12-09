package com.electra.core.features.stationsearch.data.repository

import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.features.stationsearch.data.remote.StationDataSource
import com.electra.core.features.stationsearch.data.remote.dto.StationDto
import com.electra.core.features.stationsearch.domain.model.PaymentMethod
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class StationRepositoryImplTest {

    private class TestDispatcherProvider(
        dispatcher: CoroutineDispatcher,
    ) : ElectraDispatcherProvider {
        override val main: CoroutineDispatcher = dispatcher
        override val io: CoroutineDispatcher = dispatcher
        override val default: CoroutineDispatcher = dispatcher
    }

    private class FakeStationDataSource(
        private val result: Result<List<StationDto>>,
    ) : StationDataSource {
        override suspend fun fetchStations(): List<StationDto> = result.getOrThrow()
    }

    // Verifies that StationRepositoryImpl maps DTOs to domain models and ignores unknown payment methods.
    @Test
    fun mapsDtosToDomainAndIgnoresUnknownPayments() = runTest {
        val dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
        val dto = StationDto(
            id = "st-1",
            name = "Electra Test",
            operatorName = "Electra",
            isElectra = true,
            isRecommended = true,
            pricePerKwhEur = 0.44,
            travelTimeMinutes = 6,
            distanceKm = 3.5,
            maxPowerKw = 300,
            reliabilityPercent = 98,
            availableConnectors = 4,
            totalConnectors = 6,
            acceptedPayments = listOf("credit_card", "APP", "UNKNOWN_METHOD"),
        )
        val repository = StationRepositoryImpl(
            dataSource = FakeStationDataSource(Result.success(listOf(dto))),
            dispatchers = dispatchers,
        )

        val stations = repository.fetchStations()

        assertEquals(1, stations.size)
        val station = stations.first()
        assertEquals("st-1", station.id)
        assertEquals(setOf(PaymentMethod.CREDIT_CARD, PaymentMethod.APP), station.acceptedPayments)
    }

    // Verifies that StationRepositoryImpl propagates data source failures without swallowing them.
    @Test
    fun propagatesDataSourceErrors() = runTest {
        val dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
        val repository = StationRepositoryImpl(
            dataSource = FakeStationDataSource(Result.failure(IllegalStateException("Network down"))),
            dispatchers = dispatchers,
        )

        assertFailsWith<IllegalStateException> {
            repository.fetchStations()
        }
    }
}
