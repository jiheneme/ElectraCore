package com.electra.core.domain.repository

import com.electra.core.domain.model.ChargingStation

public interface StationRepository {
    public suspend fun fetchStations(): List<ChargingStation>
}
