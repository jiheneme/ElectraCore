package com.electra.core

import com.electra.core.async.DefaultElectraDispatcherProvider
import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.data.remote.LocalStationDataSource
import com.electra.core.data.repository.StationRepositoryImpl
import com.electra.core.domain.repository.StationRepository
import com.electra.core.domain.usecase.DefaultSearchStationsUseCase
import com.electra.core.domain.usecase.SearchStationsUseCase
import com.electra.core.network.ElectraHttpClientFactory
import com.electra.core.network.ElectraNetworkConfig
import com.electra.core.network.ElectraSseClient
import com.electra.core.network.KtorSseClient
import com.electra.core.presentation.StationSearchViewModel
import io.ktor.client.HttpClient

/**
 * Public facade for the ElectraCore KMP library.
 * Keeps Ktor, serialization, DTOs, and implementations strictly internal
 * so host apps only interact with domain contracts and shared ViewModels.
 */
public class ElectraCoreSDK internal constructor(
    public val config: ElectraNetworkConfig,
    internal val dispatchers: ElectraDispatcherProvider,
    internal val httpClient: HttpClient,
    internal val sseClient: ElectraSseClient,
    public val stationRepository: StationRepository,
    public val searchStationsUseCase: SearchStationsUseCase,
) {
    public constructor(config: ElectraNetworkConfig) : this(
        config = config,
        dispatchers = DefaultElectraDispatcherProvider,
        httpClient = ElectraHttpClientFactory.create(config),
    )

    internal constructor(
        config: ElectraNetworkConfig,
        dispatchers: ElectraDispatcherProvider,
        httpClient: HttpClient,
    ) : this(
        config = config,
        dispatchers = dispatchers,
        httpClient = httpClient,
        sseClient = KtorSseClient(httpClient),
        stationRepository = StationRepositoryImpl(
            dataSource = LocalStationDataSource(),
            dispatchers = dispatchers,
        ),
    )

    internal constructor(
        config: ElectraNetworkConfig,
        dispatchers: ElectraDispatcherProvider,
        httpClient: HttpClient,
        sseClient: ElectraSseClient,
        stationRepository: StationRepository,
    ) : this(
        config = config,
        dispatchers = dispatchers,
        httpClient = httpClient,
        sseClient = sseClient,
        stationRepository = stationRepository,
        searchStationsUseCase = DefaultSearchStationsUseCase(stationRepository),
    )

    public fun createStationSearchViewModel(): StationSearchViewModel =
        StationSearchViewModel(
            searchStationsUseCase = searchStationsUseCase,
            dispatchers = dispatchers,
        )

    public fun close() {
        httpClient.close()
    }
}
