package com.electra.core.features.stationsearch.data.remote

import com.electra.core.features.stationsearch.data.remote.dto.StationDto

internal interface StationDataSource {
    suspend fun fetchStations(): List<StationDto>
}

/**
 * In-memory station catalog mirroring realistic Electra & partner stations.
 * Swappable with a Ktor remote data source without touching Domain or Presentation (DIP).
 */
internal class LocalStationDataSource : StationDataSource {

    override suspend fun fetchStations(): List<StationDto> = listOf(
        StationDto(
            id = "izivia-orgeval",
            name = "IZIVIA FAST McDonald's Orgeval",
            operatorName = "Izivia",
            isElectra = false,
            isRecommended = true,
            pricePerKwhEur = 0.30,
            travelTimeMinutes = 7,
            distanceKm = 4.2,
            maxPowerKw = 380,
            reliabilityPercent = 88,
            availableConnectors = 6,
            totalConnectors = 6,
            acceptedPayments = listOf("CREDIT_CARD", "APP", "CHARGING_CARD"),
        ),
        StationDto(
            id = "electra-velizy",
            name = "Electra — Vélizy 2",
            operatorName = "Electra",
            isElectra = true,
            isRecommended = true,
            pricePerKwhEur = 0.44,
            travelTimeMinutes = 6,
            distanceKm = 3.8,
            maxPowerKw = 300,
            reliabilityPercent = 97,
            availableConnectors = 8,
            totalConnectors = 10,
            acceptedPayments = listOf("CREDIT_CARD", "APP", "CHARGING_CARD", "AUTOCHARGE"),
        ),
        StationDto(
            id = "izivia-montesson",
            name = "IZIVIA FAST McDonald's Montesson",
            operatorName = "Izivia",
            isElectra = false,
            isRecommended = false,
            pricePerKwhEur = 0.30,
            travelTimeMinutes = 8,
            distanceKm = 5.1,
            maxPowerKw = 380,
            reliabilityPercent = 81,
            availableConnectors = 6,
            totalConnectors = 6,
            acceptedPayments = listOf("CREDIT_CARD", "APP"),
        ),
        StationDto(
            id = "carrefour-chambourcy",
            name = "Carrefour Energies by Allego - Chambourcy",
            operatorName = "Allego",
            isElectra = false,
            isRecommended = false,
            pricePerKwhEur = 0.59,
            travelTimeMinutes = 5,
            distanceKm = 2.9,
            maxPowerKw = 300,
            reliabilityPercent = 94,
            availableConnectors = 13,
            totalConnectors = 16,
            acceptedPayments = listOf("CREDIT_CARD", "CHARGING_CARD"),
        ),
        StationDto(
            id = "electra-saint-germain",
            name = "Electra — Saint-Germain-en-Laye",
            operatorName = "Electra",
            isElectra = true,
            isRecommended = false,
            pricePerKwhEur = 0.49,
            travelTimeMinutes = 11,
            distanceKm = 7.4,
            maxPowerKw = 225,
            reliabilityPercent = 96,
            availableConnectors = 4,
            totalConnectors = 6,
            acceptedPayments = listOf("CREDIT_CARD", "APP", "AUTOCHARGE"),
        ),
        StationDto(
            id = "electra-poissy-ac",
            name = "Electra — Poissy Centre",
            operatorName = "Electra",
            isElectra = true,
            isRecommended = false,
            pricePerKwhEur = 0.39,
            travelTimeMinutes = 9,
            distanceKm = 5.8,
            maxPowerKw = 22,
            reliabilityPercent = 91,
            availableConnectors = 0,
            totalConnectors = 4,
            acceptedPayments = listOf("APP", "CHARGING_CARD"),
        ),
        StationDto(
            id = "city-charge-nanterre",
            name = "Nanterre Préfecture — Borne 50 kW",
            operatorName = "CityCharge",
            isElectra = false,
            isRecommended = false,
            pricePerKwhEur = 0.42,
            travelTimeMinutes = 14,
            distanceKm = 9.5,
            maxPowerKw = 50,
            reliabilityPercent = 79,
            availableConnectors = 2,
            totalConnectors = 4,
            acceptedPayments = listOf("CREDIT_CARD", "CHARGING_CARD"),
        ),
    )
}
