package com.electra.core.features.stationsearch.domain.model

public enum class ChargingSpeedTier(
    public val minPowerKw: Int,
    public val maxPowerKw: Int?,
) {
    SLOW(minPowerKw = 0, maxPowerKw = 22),
    NORMAL(minPowerKw = 23, maxPowerKw = 99),
    FAST(minPowerKw = 100, maxPowerKw = 299),
    ULTRA_FAST(minPowerKw = 300, maxPowerKw = null),
}
