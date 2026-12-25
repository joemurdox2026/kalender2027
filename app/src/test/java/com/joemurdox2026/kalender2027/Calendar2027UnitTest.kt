package com.joemurdox2026.kalender2027

import com.joemurdox2026.kalender2027.util.DateUtils
import com.joemurdox2026.kalender2027.util.SafeUrlHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class Calendar2027UnitTest {

    @Test
    fun january2027StartsOnFridayWithFourLeadingEmptyCells() {
        val grid = DateUtils.generateMonthGrid(2027, 1)
        // Jan 1, 2027 is Friday -> Mon(0), Tue(1), Wed(2), Thu(3) are null
        assertNull(grid[0])
        assertNull(grid[1])
        assertNull(grid[2])
        assertNull(grid[3])
        assertEquals(LocalDate.of(2027, 1, 1), grid[4])
        assertEquals(DayOfWeek.FRIDAY, grid[4]?.dayOfWeek)
        assertEquals(31, grid.filterNotNull().size)
        assertEquals(0, grid.size % 7)
    }

    @Test
    fun february2027Has28DaysAndStartsOnMonday() {
        val grid = DateUtils.generateMonthGrid(2027, 2)
        // Feb 1, 2027 is Monday -> 0 leading empty cells
        assertEquals(LocalDate.of(2027, 2, 1), grid[0])
        assertEquals(28, grid.filterNotNull().size)
        assertEquals(28, grid.size)
    }

    @Test
    fun allTwelveMonths2027Have365DaysTotal() {
        val totalDays = (1..12).sumOf { month ->
            DateUtils.generateMonthGrid(2027, month).filterNotNull().size
        }
        assertEquals(365, totalDays)
    }

    @Test
    fun safeUrlHelperAllowsOnlyValidHttpsUrls() {
        assertTrue(SafeUrlHelper.isSafeHttpsUrl("https://setneg.go.id/berita"))
        assertTrue(SafeUrlHelper.isSafeHttpsUrl("https://api.frankfurter.app/latest?from=USD&to=IDR"))
        assertNotNull(SafeUrlHelper.sanitizeHttpsUrl("https://www.jakarta.go.id/"))

        assertFalse(SafeUrlHelper.isSafeHttpsUrl("http://example.com"))
        assertFalse(SafeUrlHelper.isSafeHttpsUrl("javascript:alert(1)"))
        assertFalse(SafeUrlHelper.isSafeHttpsUrl("file:///etc/passwd"))
        assertFalse(SafeUrlHelper.isSafeHttpsUrl("intent://scan/#Intent;scheme=zxing;end"))
        assertFalse(SafeUrlHelper.isSafeHttpsUrl("https://"))
        assertFalse(SafeUrlHelper.isSafeHttpsUrl(""))
        assertNull(SafeUrlHelper.sanitizeHttpsUrl("http://insecure.example.com"))
    }
}
