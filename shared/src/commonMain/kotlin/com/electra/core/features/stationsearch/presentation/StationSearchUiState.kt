package com.electra.core.features.stationsearch.presentation

import com.electra.core.features.stationsearch.domain.model.ChargingStation
import com.electra.core.features.stationsearch.domain.model.StationSearchFilters
import com.electra.core.features.stationsearch.domain.model.StationSortOption
import com.electra.core.result.ElectraError

public data class StationSearchUiState(
    val filters: StationSearchFilters = StationSearchFilters(),
    val sortOption: StationSortOption = StationSortOption.BEST,
    val stations: List<ChargingStation> = emptyList(),
    val isLoading: Boolean = false,
    val error: ElectraError? = null,
)
