package com.electra.core.presentation

import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.data.remote.LocalStationDataSource
import com.electra.core.data.repository.StationRepositoryImpl
import com.electra.core.domain.model.ChargingSpeedTier
import com.electra.core.domain.model.PaymentMethod
import com.electra.core.domain.model.StationSortOption
import com.electra.core.domain.usecase.DefaultSearchStationsUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class StationSearchViewModelTest {

    private class TestDispatcherProvider(
        dispatcher: CoroutineDispatcher,
    ) : ElectraDispatcherProvider {
        override val main: CoroutineDispatcher = dispatcher
        override val io: CoroutineDispatcher = dispatcher
        override val default: CoroutineDispatcher = dispatcher
    }

    // Verifies that toggling filters, searching, and clearing filters update uiState consistently.
    @Test
    fun togglesFiltersSearchesAndClearsState() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = TestDispatcherProvider(testDispatcher)
        val repository = StationRepositoryImpl(LocalStationDataSource(), dispatchers)
        val viewModel = StationSearchViewModel(
            searchStationsUseCase = DefaultSearchStationsUseCase(repository),
            dispatchers = dispatchers,
        )

        viewModel.toggleOnlyAvailable()
        viewModel.toggleElectraOnly()
        viewModel.togglePaymentMethod(PaymentMethod.AUTOCHARGE)
        viewModel.updateSpeedRange(ChargingSpeedTier.FAST, ChargingSpeedTier.ULTRA_FAST)

        viewModel.searchStations()
        advanceUntilIdle()

        val stateAfterSearch = viewModel.uiState.value
        assertFalse(stateAfterSearch.isLoading)
        assertTrue(stateAfterSearch.stations.isNotEmpty())
        assertTrue(stateAfterSearch.stations.all { it.isElectra && it.hasAvailableConnectors })

        viewModel.selectSortOption(StationSortOption.CHEAPEST)
        advanceUntilIdle()
        assertEquals(StationSortOption.CHEAPEST, viewModel.uiState.value.sortOption)

        viewModel.clearFilters()
        assertTrue(viewModel.uiState.value.filters.isDefault)

        viewModel.clear()
    }
}
