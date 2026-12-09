package com.electra.core.features.stationsearch.presentation

import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.features.stationsearch.domain.model.ChargingSpeedTier
import com.electra.core.features.stationsearch.domain.model.PaymentMethod
import com.electra.core.features.stationsearch.domain.model.StationSearchFilters
import com.electra.core.features.stationsearch.domain.model.StationSortOption
import com.electra.core.features.stationsearch.domain.usecase.SearchStationsUseCase
import com.electra.core.presentation.ElectraViewModel
import com.electra.core.result.toElectraError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Shared KMP ViewModel driving both the Station Filters screen and Station Results List screen.
 * Consumed directly by SwiftUI (via SKIE StateFlow -> AsyncSequence) and Jetpack Compose.
 */
public class StationSearchViewModel internal constructor(
    private val searchStationsUseCase: SearchStationsUseCase,
    dispatchers: ElectraDispatcherProvider,
) : ElectraViewModel(dispatchers) {
    private val _uiState = MutableStateFlow(StationSearchUiState())
    public val uiState: StateFlow<StationSearchUiState> = _uiState.asStateFlow()

    public fun toggleOnlyAvailable() {
        updateFilters { it.copy(onlyAvailable = !it.onlyAvailable) }
    }

    public fun toggleFastOnly() {
        updateFilters { current ->
            val nextFast = !current.fastOnly
            current.copy(
                fastOnly = nextFast,
                minSpeedTier = if (nextFast && current.minSpeedTier.ordinal < ChargingSpeedTier.FAST.ordinal) {
                    ChargingSpeedTier.FAST
                } else {
                    current.minSpeedTier
                },
            )
        }
    }

    public fun toggleElectraOnly() {
        updateFilters { it.copy(electraOnly = !it.electraOnly) }
    }

    public fun selectSpeedTier(tier: ChargingSpeedTier) {
        val current = _uiState.value.filters
        if (current.minSpeedTier == tier && current.maxSpeedTier == tier) {
            updateSpeedRange(ChargingSpeedTier.SLOW, ChargingSpeedTier.ULTRA_FAST)
        } else if (tier.ordinal < current.minSpeedTier.ordinal) {
            updateSpeedRange(tier, current.maxSpeedTier)
        } else if (tier.ordinal > current.maxSpeedTier.ordinal) {
            updateSpeedRange(current.minSpeedTier, tier)
        } else {
            updateSpeedRange(tier, ChargingSpeedTier.ULTRA_FAST)
        }
    }

    public fun updateSpeedRange(minTier: ChargingSpeedTier, maxTier: ChargingSpeedTier) {
        val orderedMin = if (minTier.ordinal <= maxTier.ordinal) minTier else maxTier
        val orderedMax = if (minTier.ordinal <= maxTier.ordinal) maxTier else minTier
        updateFilters {
            it.copy(
                minSpeedTier = orderedMin,
                maxSpeedTier = orderedMax,
                fastOnly = orderedMin.ordinal >= ChargingSpeedTier.FAST.ordinal && it.fastOnly,
            )
        }
    }

    public fun togglePaymentMethod(method: PaymentMethod) {
        updateFilters { current ->
            val updated = if (method in current.acceptedPayments) {
                current.acceptedPayments - method
            } else {
                current.acceptedPayments + method
            }
            current.copy(acceptedPayments = updated)
        }
    }

    public fun clearFilters() {
        _uiState.update { it.copy(filters = StationSearchFilters()) }
    }

    public fun selectSortOption(option: StationSortOption) {
        _uiState.update { it.copy(sortOption = option) }
        searchStations()
    }

    public fun searchStations() {
        val snapshot = _uiState.value
        scope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val results = searchStationsUseCase.execute(
                    filters = snapshot.filters,
                    sortOption = snapshot.sortOption,
                )
                _uiState.update {
                    it.copy(
                        stations = results,
                        isLoading = false,
                        error = null,
                    )
                }
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.toElectraError(),
                    )
                }
            }
        }
    }

    private fun updateFilters(transform: (StationSearchFilters) -> StationSearchFilters) {
        _uiState.update { it.copy(filters = transform(it.filters)) }
    }
}
