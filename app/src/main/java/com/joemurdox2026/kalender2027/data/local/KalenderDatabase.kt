package com.joemurdox2026.kalender2027.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HolidayEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KalenderDatabase : RoomDatabase() {
    abstract fun holidayDao(): HolidayDao

    companion object {
        private const val DB_NAME = "kalender2027.db"

        @Volatile
        private var INSTANCE: KalenderDatabase? = null

        fun getInstance(context: Context): KalenderDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KalenderDatabase::class.java,
                    DB_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
