package com.joemurdox2026.kalender2027.domain.model

enum class HolidayCategory(val label: String) {
    LIBUR_NASIONAL("Libur Nasional"),
    CUTI_BERSAMA("Cuti Bersama");

    companion object {
        fun fromString(value: String): HolidayCategory {
            return if (value.equals("CUTI_BERSAMA", ignoreCase = true)) {
                CUTI_BERSAMA
            } else {
                LIBUR_NASIONAL
            }
        }
    }
}

data class Holiday(
    val date: String,
    val name: String,
    val category: HolidayCategory,
    val history: String,
    val isPolicyUpdated: Boolean = false
)

enum class EventCategory(val label: String) {
    SEMUA("Semua"),
    DEMO("Demo"),
    KONSER("Konser"),
    LAINNYA("Lainnya")
}

data class JakartaEvent(
    val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val publishedAt: String,
    val category: EventCategory,
    val url: String
)

enum class TechCategory(val label: String) {
    SEMUA("Semua"),
    AI("AI"),
    SECURITY("Security"),
    OS("OS"),
    DB("DB"),
    BREACH_RANSOMWARE("Breach/Ransomware")
}

enum class UrgencyLevel(val label: String) {
    TINGGI("Tinggi"),
    SEDANG("Sedang"),
    INFO("Info")
}

data class TechSecurityItem(
    val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val publishedAt: String,
    val category: TechCategory,
    val urgency: UrgencyLevel,
    val url: String
)

data class ExchangeRateInfo(
    val usdToIdr: Double,
    val source: String,
    val rateDate: String,
    val fetchedAtLabel: String,
    val isOfflineCache: Boolean = false
)

data class ExchangeRatePoint(
    val date: String,
    val label: String,
    val rate: Double
)

data class CurrencyHistoryData(
    val month: Int,
    val yearShown: Int,
    val isHistoricalReference: Boolean,
    val points: List<ExchangeRatePoint>,
    val note: String
)

data class PolicyMetadata(
    val version: String,
    val skbNumber: String,
    val updatedAt: String,
    val source: String,
    val hasNewRevision: Boolean = false,
    val lastCheckedLabel: String = "Belum diperiksa"
)

sealed interface PolicySyncResult {
    data class Updated(val version: String, val skbNumber: String, val count: Int) : PolicySyncResult
    data class UpToDate(val version: String, val skbNumber: String) : PolicySyncResult
    data class FallbackLocal(val reason: String) : PolicySyncResult
}
