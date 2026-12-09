package com.electra.core.features.stationsearch.domain.repository

import com.electra.core.features.stationsearch.domain.model.ChargingStation

public interface StationRepository {
    public suspend fun fetchStations(): List<ChargingStation>
}
