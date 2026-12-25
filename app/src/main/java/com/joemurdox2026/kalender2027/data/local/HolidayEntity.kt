package com.joemurdox2026.kalender2027.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.joemurdox2026.kalender2027.domain.model.Holiday
import com.joemurdox2026.kalender2027.domain.model.HolidayCategory

@Entity(tableName = "holidays_2027")
data class HolidayEntity(
    @PrimaryKey
    val date: String,
    val name: String,
    val category: String,
    val history: String,
    val isPolicyUpdated: Boolean = false
)

fun HolidayEntity.toDomain(): Holiday {
    return Holiday(
        date = date,
        name = name,
        category = HolidayCategory.fromString(category),
        history = history,
        isPolicyUpdated = isPolicyUpdated
    )
}
