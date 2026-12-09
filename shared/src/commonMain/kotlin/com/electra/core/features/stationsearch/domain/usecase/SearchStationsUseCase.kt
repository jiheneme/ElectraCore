package com.electra.core.features.stationsearch.domain.usecase

import com.electra.core.features.stationsearch.domain.model.ChargingStation
import com.electra.core.features.stationsearch.domain.model.StationSearchFilters
import com.electra.core.features.stationsearch.domain.model.StationSortOption

public interface SearchStationsUseCase {
    public suspend fun execute(
        filters: StationSearchFilters,
        sortOption: StationSortOption,
    ): List<ChargingStation>
}
