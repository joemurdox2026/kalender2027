package com.joemurdox2026.kalender2027.data.repository

import android.content.Context
import com.joemurdox2026.kalender2027.data.local.HolidayDao
import com.joemurdox2026.kalender2027.data.local.HolidayEntity
import com.joemurdox2026.kalender2027.data.local.PreferencesManager
import com.joemurdox2026.kalender2027.data.local.toDomain
import com.joemurdox2026.kalender2027.data.remote.HolidayApiService
import com.joemurdox2026.kalender2027.data.remote.HolidayDatasetDto
import com.joemurdox2026.kalender2027.data.remote.NetworkModule
import com.joemurdox2026.kalender2027.domain.model.Holiday
import com.joemurdox2026.kalender2027.domain.model.PolicyMetadata
import com.joemurdox2026.kalender2027.domain.model.PolicySyncResult
import com.joemurdox2026.kalender2027.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class HolidayRepository(
    private val context: Context,
    private val holidayDao: HolidayDao,
    private val preferencesManager: PreferencesManager,
    private val holidayApi: HolidayApiService
) {
    val holidaysFlow: Flow<List<Holiday>> = holidayDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    val policyMetadataFlow: Flow<PolicyMetadata> = preferencesManager.policyMetadataFlow

    suspend fun ensureSeededFromAssets() = withContext(Dispatchers.IO) {
        if (holidayDao.count() > 0) return@withContext
        val localDataset = readLocalAssetDataset() ?: return@withContext
        val entities = localDataset.holidays.map {
            HolidayEntity(
                date = it.date,
                name = it.name,
                category = it.category,
                history = it.history,
                isPolicyUpdated = false
            )
        }
        holidayDao.replaceAll(entities)
        preferencesManager.savePolicyMetadata(
            PolicyMetadata(
                version = localDataset.version,
                skbNumber = localDataset.skbNumber,
                updatedAt = localDataset.updatedAt,
                source = localDataset.source,
                hasNewRevision = false,
                lastCheckedLabel = "Data bawaan aplikasi"
            )
        )
    }

    suspend fun checkPolicyUpdate(): PolicySyncResult = withContext(Dispatchers.IO) {
        val checkedAt = DateUtils.formatCurrentTimestamp()
        try {
            val remote = holidayApi.fetchHolidays2027()
            if (remote.holidays.isEmpty()) {
                preferencesManager.updatePolicyLastChecked(checkedAt)
                return@withContext PolicySyncResult.FallbackLocal("Data pembaruan kosong, menggunakan data lokal.")
            }

            val currentEntities = holidayDao.getAll()
            val currentMetadata = preferencesManager.policyMetadataFlow.first()
            val currentMap = currentEntities.associateBy { it.date }

            val remoteChanged = remote.version != currentMetadata.version ||
                remote.skbNumber != currentMetadata.skbNumber ||
                remote.holidays.size != currentEntities.size ||
                remote.holidays.any { dto ->
                    val existing = currentMap[dto.date]
                    existing == null ||
                        existing.name != dto.name ||
                        existing.category != dto.category
                }

            if (remoteChanged) {
                val updatedEntities = remote.holidays.map { dto ->
                    val existing = currentMap[dto.date]
                    val itemChanged = existing == null ||
                        existing.name != dto.name ||
                        existing.category != dto.category
                    HolidayEntity(
                        date = dto.date,
                        name = dto.name,
                        category = dto.category,
                        history = dto.history,
                        isPolicyUpdated = itemChanged
                    )
                }
                holidayDao.replaceAll(updatedEntities)
                preferencesManager.savePolicyMetadata(
                    PolicyMetadata(
                        version = remote.version,
                        skbNumber = remote.skbNumber,
                        updatedAt = remote.updatedAt,
                        source = remote.source,
                        hasNewRevision = true,
                        lastCheckedLabel = checkedAt
                    )
                )
                PolicySyncResult.Updated(
                    version = remote.version,
                    skbNumber = remote.skbNumber,
                    count = updatedEntities.size
                )
            } else {
                preferencesManager.updatePolicyLastChecked(checkedAt)
                PolicySyncResult.UpToDate(
                    version = currentMetadata.version,
                    skbNumber = currentMetadata.skbNumber
                )
            }
        } catch (_: Exception) {
            ensureSeededFromAssets()
            preferencesManager.updatePolicyLastChecked(checkedAt)
            PolicySyncResult.FallbackLocal("Tidak dapat terhubung ke server SKB. Menampilkan data lokal resmi.")
        }
    }

    private fun readLocalAssetDataset(): HolidayDatasetDto? {
        return try {
            val content = context.assets.open("holidays_2027.json")
                .bufferedReader()
                .use { it.readText() }
            NetworkModule.json.decodeFromString(HolidayDatasetDto.serializer(), content)
        } catch (_: Exception) {
            null
        }
    }
}
