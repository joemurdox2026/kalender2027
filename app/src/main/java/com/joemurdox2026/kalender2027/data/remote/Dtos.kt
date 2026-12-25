package com.joemurdox2026.kalender2027.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class HolidayDatasetDto(
    val year: Int,
    val version: String,
    val skbNumber: String,
    val updatedAt: String,
    val source: String,
    val holidays: List<HolidayDto>
)

@Serializable
data class HolidayDto(
    val date: String,
    val name: String,
    val category: String,
    val history: String
)

@Serializable
data class FrankfurterResponseDto(
    val amount: Double = 1.0,
    val base: String = "USD",
    val date: String = "",
    val rates: Map<String, Double> = emptyMap()
)

@Serializable
data class OpenErApiResponseDto(
    val result: String = "",
    val time_last_update_utc: String = "",
    val base_code: String = "USD",
    val rates: Map<String, Double> = emptyMap()
)

@Serializable
data class FrankfurterTimeSeriesResponseDto(
    val amount: Double = 1.0,
    val base: String = "USD",
    val start_date: String = "",
    val end_date: String = "",
    val rates: Map<String, Map<String, Double>> = emptyMap()
)
