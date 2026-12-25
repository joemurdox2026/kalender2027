package com.joemurdox2026.kalender2027.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HolidayDao {
    @Query("SELECT * FROM holidays_2027 ORDER BY date ASC")
    fun observeAll(): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays_2027 ORDER BY date ASC")
    suspend fun getAll(): List<HolidayEntity>

    @Query("SELECT COUNT(*) FROM holidays_2027")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(holidays: List<HolidayEntity>)

    @Query("DELETE FROM holidays_2027")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(holidays: List<HolidayEntity>) {
        clearAll()
        insertAll(holidays)
    }
}
