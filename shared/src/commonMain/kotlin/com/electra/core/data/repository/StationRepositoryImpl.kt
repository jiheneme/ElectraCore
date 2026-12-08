package com.electra.core.data.repository

import com.electra.core.async.ElectraDispatcherProvider
import com.electra.core.data.mapper.toDomain
import com.electra.core.data.remote.StationDataSource
import com.electra.core.domain.model.ChargingStation
import com.electra.core.domain.repository.StationRepository
import kotlinx.coroutines.withContext

internal class StationRepositoryImpl(
    private val dataSource: StationDataSource,
    private val dispatchers: ElectraDispatcherProvider,
) : StationRepository {

    override suspend fun fetchStations(): List<ChargingStation> = withContext(dispatchers.io) {
        dataSource.fetchStations().map { it.toDomain() }
    }
}
