package com.electra.core.domain.usecase

import com.electra.core.domain.model.ChargingStation
import com.electra.core.domain.model.StationSearchFilters
import com.electra.core.domain.model.StationSortOption

public interface SearchStationsUseCase {
    public suspend fun execute(
        filters: StationSearchFilters,
        sortOption: StationSortOption,
    ): List<ChargingStation>
}
