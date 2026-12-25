package com.joemurdox2026.kalender2027.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

object DateUtils {
    const val CALENDAR_YEAR = 2027

    private val indonesianLocale = Locale("id", "ID")

    val monthNames = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val monthShortNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    val dayHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun monthName(month: Int): String {
        return monthNames.getOrElse(month - 1) { "Januari" }
    }

    fun monthShortName(month: Int): String {
        return monthShortNames.getOrElse(month - 1) { "Jan" }
    }

    /**
     * Generates calendar cells for the given month in 2027 starting from Monday (Sen) to Sunday (Min).
     * Leading/trailing empty cells are represented as null.
     */
    fun generateMonthGrid(year: Int = CALENDAR_YEAR, month: Int): List<LocalDate?> {
        val yearMonth = YearMonth.of(year, month)
        val firstDay = yearMonth.atDay(1)
        val daysInMonth = yearMonth.lengthOfMonth()
        val leadingEmpty = firstDay.dayOfWeek.value - DayOfWeek.MONDAY.value // Mon=0 .. Sun=6

        val cells = mutableListOf<LocalDate?>()
        repeat(leadingEmpty) { cells.add(null) }
        for (day in 1..daysInMonth) {
            cells.add(yearMonth.atDay(day))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun parseIsoDate(dateStr: String): LocalDate? {
        return try {
            LocalDate.parse(dateStr.trim(), isoFormatter)
        } catch (_: Exception) {
            null
        }
    }

    fun formatFullIndonesianDate(dateStr: String): String {
        val date = parseIsoDate(dateStr) ?: return dateStr
        val dayName = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "Senin"
            DayOfWeek.TUESDAY -> "Selasa"
            DayOfWeek.WEDNESDAY -> "Rabu"
            DayOfWeek.THURSDAY -> "Kamis"
            DayOfWeek.FRIDAY -> "Jumat"
            DayOfWeek.SATURDAY -> "Sabtu"
            DayOfWeek.SUNDAY -> "Minggu"
            null -> ""
        }
        return "$dayName, ${date.dayOfMonth} ${monthName(date.monthValue)} ${date.year}"
    }

    fun formatCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesianLocale)
        return sdf.format(Date())
    }

    fun formatIdr(amount: Double): String {
        val format = NumberFormat.getNumberInstance(indonesianLocale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        return "Rp ${format.format(amount)}"
    }
}
