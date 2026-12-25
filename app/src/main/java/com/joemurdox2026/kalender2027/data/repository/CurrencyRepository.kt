package com.joemurdox2026.kalender2027.data.repository

import com.joemurdox2026.kalender2027.data.local.PreferencesManager
import com.joemurdox2026.kalender2027.data.remote.ExchangeRateApiService
import com.joemurdox2026.kalender2027.domain.model.ExchangeRateInfo
import com.joemurdox2026.kalender2027.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CurrencyRepository(
    private val api: ExchangeRateApiService,
    private val preferencesManager: PreferencesManager
) {
    val cachedRateFlow: Flow<ExchangeRateInfo?> = preferencesManager.cachedExchangeRateFlow

    suspend fun refreshUsdToIdr(): ExchangeRateInfo? = withContext(Dispatchers.IO) {
        val fetchedAt = DateUtils.formatCurrentTimestamp()

        // Primary keyless public API: Frankfurter (ECB reference rate)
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

        // Secondary keyless public API: Open ExchangeRate API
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
}
