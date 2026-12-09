package com.electra.core.features.stationsearch.domain.model

public data class ChargingStation(
    val id: String,
    val name: String,
    val operatorName: String,
    val isElectra: Boolean,
    val isRecommended: Boolean,
    val pricePerKwhEur: Double,
    val travelTimeMinutes: Int,
    val distanceKm: Double,
    val maxPowerKw: Int,
    val reliabilityPercent: Int,
    val availableConnectors: Int,
    val totalConnectors: Int,
    val acceptedPayments: Set<PaymentMethod>,
) {
    public val hasAvailableConnectors: Boolean
        get() = availableConnectors > 0
}
