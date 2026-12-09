package com.electra.core.features.stationsearch.domain.model

public data class StationSearchFilters(
    val onlyAvailable: Boolean = false,
    val fastOnly: Boolean = false,
    val electraOnly: Boolean = false,
    val minSpeedTier: ChargingSpeedTier = ChargingSpeedTier.SLOW,
    val maxSpeedTier: ChargingSpeedTier = ChargingSpeedTier.ULTRA_FAST,
    val acceptedPayments: Set<PaymentMethod> = emptySet(),
) {
    public val activeFilterCount: Int
        get() {
            var count = 0
            if (onlyAvailable) count++
            if (fastOnly) count++
            if (electraOnly) count++
            if (minSpeedTier != ChargingSpeedTier.SLOW || maxSpeedTier != ChargingSpeedTier.ULTRA_FAST) count++
            count += acceptedPayments.size
            return count
        }

    public val isDefault: Boolean
        get() = activeFilterCount == 0
}
