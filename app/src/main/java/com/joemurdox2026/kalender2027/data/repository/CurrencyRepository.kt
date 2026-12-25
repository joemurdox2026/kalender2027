package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.local.PreferencesManager
import com.joemurdox2026.kalender2027.data.remote.ExchangeRateApiService
import com.joemurdox2026.kalender2027.domain.model.CurrencyHistoryData
import com.joemurdox2026.kalender2027.domain.model.ExchangeRateInfo
import com.joemurdox2026.kalender2027.domain.model.ExchangeRatePoint
import com.joemurdox2026.kalender2027.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class CurrencyRepository(
    private val api: ExchangeRateApiService,
    private val preferencesManager: PreferencesManager
) {
    val cachedRateFlow: Flow<ExchangeRateInfo?> = preferencesManager.cachedExchangeRateFlow

    suspend fun refreshUsdToIdr(): ExchangeRateInfo? = withContext(Dispatchers.IO) {
        val fetchedAt = DateUtils.formatCurrentTimestamp()

        try {
            val response = api.fetchFromFrankfurter()
            val idrRate = response.rates["IDR"]
            if (idrRate != null && idrRate > 0.0) {
                val info = ExchangeRateInfo(
                    usdToIdr = idrRate,
                    source = "Frankfurter API (ECB)",
                    rateDate = response.date.ifBlank { fetchedAt },
                    fetchedAtLabel = fetchedAt,
                    isOfflineCache = false
                )
                preferencesManager.saveExchangeRate(info)
                return@withContext info
            }
        } catch (_: Exception) {
            // Fall through to secondary keyless API
        }

        try {
            val response = api.fetchFromOpenEr("https://open.er-api.com/v6/latest/USD")
            val idrRate = response.rates["IDR"]
            if (idrRate != null && idrRate > 0.0) {
                val info = ExchangeRateInfo(
                    usdToIdr = idrRate,
                    source = "Open ExchangeRate API",
                    rateDate = response.time_last_update_utc.take(16).ifBlank { fetchedAt },
                    fetchedAtLabel = fetchedAt,
                    isOfflineCache = false
                )
                preferencesManager.saveExchangeRate(info)
                return@withContext info
            }
        } catch (_: Exception) {
            // Fall through to local cache
        }

        preferencesManager.getCachedExchangeRate()
    }

    /**
     * Fetches daily USD/IDR time series for the selected month in 2027.
     * If that month in 2027 has not occurred yet, gracefully loads the same month from the
     * most recent available year (2026 or 2025) as a clearly labeled historical reference.
     */
    suspend fun fetchMonthlyHistory(month: Int): CurrencyHistoryData = withContext(Dispatchers.IO) {
        val safeMonth = month.coerceIn(1, 12)
        val today = LocalDate.now()
        val monthLabel = DateUtils.monthName(safeMonth)

        val candidateYears = buildList {
            val target2027 = YearMonth.of(2027, safeMonth)
            if (!target2027.atDay(1).isAfter(today)) {
                add(2027)
            }
            add(2026)
            add(2025)
        }.distinct()

        for (year in candidateYears) {
            val ym = YearMonth.of(year, safeMonth)
            val start = ym.atDay(1)
            val end = if (ym.atEndOfMonth().isAfter(today)) today else ym.atEndOfMonth()
            if (end.isBefore(start)) continue

            val url = "https://api.frankfurter.app/$start..$end?from=USD&to=IDR"
            try {
                val response = api.fetchTimeSeries(url)
                val points = response.rates.entries
                    .sortedBy { it.key }
                    .mapNotNull { (dateStr, map) ->
                        val value = map["IDR"] ?: return@mapNotNull null
                        val day = dateStr.takeLast(2).trimStart('0').ifEmpty { dateStr }
                        ExchangeRatePoint(
                            date = dateStr,
                            label = day,
                            rate = value
                        )
                    }
                if (points.size >= 2) {
                    val isRef = year != 2027
                    return@withContext CurrencyHistoryData(
                        month = safeMonth,
                        yearShown = year,
                        isHistoricalReference = isRef,
                        points = points,
                        note = if (isRef) {
                            "Referensi historis $monthLabel $year (data $monthLabel 2027 belum berjalan)."
                        } else {
                            "Data aktual harian $monthLabel 2027 dari Frankfurter API."
                        }
                    )
                }
            } catch (_: Exception) {
                // Try fallback year
            }
        }

        // Offline graceful empty state
        CurrencyHistoryData(
            month = safeMonth,
            yearShown = 2027,
            isHistoricalReference = false,
            points = emptyList(),
            note = "Grafik bulan $monthLabel belum dapat dimuat saat offline. Tekan tombol Refresh saat terhubung ke internet."
        )
    }
}
