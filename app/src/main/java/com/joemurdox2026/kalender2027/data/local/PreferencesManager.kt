package com.joemurdox2026.kalender2027.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.joemurdox2026.kalender2027.domain.model.ExchangeRateInfo
import com.joemurdox2026.kalender2027.domain.model.PolicyMetadata
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kalender2027_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val USD_TO_IDR = doublePreferencesKey("usd_to_idr")
        val RATE_SOURCE = stringPreferencesKey("rate_source")
        val RATE_DATE = stringPreferencesKey("rate_date")
        val RATE_FETCHED_AT = stringPreferencesKey("rate_fetched_at")

        val POLICY_VERSION = stringPreferencesKey("policy_version")
        val POLICY_SKB_NUMBER = stringPreferencesKey("policy_skb_number")
        val POLICY_UPDATED_AT = stringPreferencesKey("policy_updated_at")
        val POLICY_SOURCE = stringPreferencesKey("policy_source")
        val POLICY_HAS_NEW_REVISION = booleanPreferencesKey("policy_has_new_revision")
        val POLICY_LAST_CHECKED = stringPreferencesKey("policy_last_checked")
    }

    val cachedExchangeRateFlow: Flow<ExchangeRateInfo?> = context.dataStore.data.map { prefs ->
        val rate = prefs[Keys.USD_TO_IDR] ?: return@map null
        ExchangeRateInfo(
            usdToIdr = rate,
            source = prefs[Keys.RATE_SOURCE] ?: "Cache Lokal",
            rateDate = prefs[Keys.RATE_DATE] ?: "-",
            fetchedAtLabel = prefs[Keys.RATE_FETCHED_AT] ?: "-",
            isOfflineCache = true
        )
    }

    val policyMetadataFlow: Flow<PolicyMetadata> = context.dataStore.data.map { prefs ->
        PolicyMetadata(
            version = prefs[Keys.POLICY_VERSION] ?: "1.0.0",
            skbNumber = prefs[Keys.POLICY_SKB_NUMBER]
                ?: "SKB 3 Menteri No. 1205 Tahun 2026, No. 3 Tahun 2026, dan No. 2 Tahun 2026",
            updatedAt = prefs[Keys.POLICY_UPDATED_AT] ?: "2026-09-15",
            source = prefs[Keys.POLICY_SOURCE] ?: "Kementerian Sekretariat Negara RI",
            hasNewRevision = prefs[Keys.POLICY_HAS_NEW_REVISION] ?: false,
            lastCheckedLabel = prefs[Keys.POLICY_LAST_CHECKED] ?: "Belum diperiksa"
        )
    }

    suspend fun saveExchangeRate(info: ExchangeRateInfo) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USD_TO_IDR] = info.usdToIdr
            prefs[Keys.RATE_SOURCE] = info.source
            prefs[Keys.RATE_DATE] = info.rateDate
            prefs[Keys.RATE_FETCHED_AT] = info.fetchedAtLabel
        }
    }

    suspend fun getCachedExchangeRate(): ExchangeRateInfo? {
        return cachedExchangeRateFlow.first()
    }

    suspend fun savePolicyMetadata(metadata: PolicyMetadata) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POLICY_VERSION] = metadata.version
            prefs[Keys.POLICY_SKB_NUMBER] = metadata.skbNumber
            prefs[Keys.POLICY_UPDATED_AT] = metadata.updatedAt
            prefs[Keys.POLICY_SOURCE] = metadata.source
            prefs[Keys.POLICY_HAS_NEW_REVISION] = metadata.hasNewRevision
            prefs[Keys.POLICY_LAST_CHECKED] = metadata.lastCheckedLabel
        }
    }

    suspend fun updatePolicyLastChecked(checkedAtLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.POLICY_LAST_CHECKED] = checkedAtLabel
        }
    }
}
