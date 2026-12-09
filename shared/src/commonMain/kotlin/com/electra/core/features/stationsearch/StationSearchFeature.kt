package com.electra.core.features.stationsearch

import com.electra.core.ElectraCoreSDK
import com.electra.core.features.stationsearch.data.remote.LocalStationDataSource
import com.electra.core.features.stationsearch.data.repository.StationRepositoryImpl
import com.electra.core.features.stationsearch.domain.repository.StationRepository
import com.electra.core.features.stationsearch.domain.usecase.SearchStationsUseCaseImpl
import com.electra.core.features.stationsearch.domain.usecase.SearchStationsUseCase
import com.electra.core.features.stationsearch.presentation.StationSearchViewModel

/**
 * Self-contained entry point for the Station Search feature.
 * Wires its internal data/domain dependencies using [ElectraCoreSDK]'s shared infrastructure
 * so [ElectraCoreSDK] remains closed for modification (Open/Closed Principle).
 */
public class StationSearchFeature(
    private val sdk: ElectraCoreSDK,
) {
    public val repository: StationRepository by lazy {
        StationRepositoryImpl(
            dataSource = LocalStationDataSource(),
            dispatchers = sdk.dispatchers,
        )
    }

    public val searchStationsUseCase: SearchStationsUseCase by lazy {
        SearchStationsUseCaseImpl(repository)
    }

    public fun createViewModel(): StationSearchViewModel =
        StationSearchViewModel(
            searchStationsUseCase = searchStationsUseCase,
            dispatchers = sdk.dispatchers,
        )
}
