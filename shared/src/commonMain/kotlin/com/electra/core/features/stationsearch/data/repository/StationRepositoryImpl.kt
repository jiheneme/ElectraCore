package com.electra.core.features.stationsearch.data.repository

import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.features.stationsearch.data.mapper.toDomain
import com.electra.core.features.stationsearch.data.remote.StationDataSource
import com.electra.core.features.stationsearch.domain.model.ChargingStation
import com.electra.core.features.stationsearch.domain.repository.StationRepository
import kotlinx.coroutines.withContext

internal class StationRepositoryImpl(
    private val dataSource: StationDataSource,
    private val dispatchers: ElectraDispatcherProvider,
) : StationRepository {

    override suspend fun fetchStations(): List<ChargingStation> = withContext(dispatchers.io) {
        dataSource.fetchStations().map { it.toDomain() }
    }
}
