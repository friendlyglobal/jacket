package io.github.friendlyglobal.jacket.data

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** The week at the head of the library: a bar for each day of it, from the day the country's week starts on. */
class WeekReadingTest {
    private val wednesday = LocalDate.of(2026, 12, 2)
    private val reading = mapOf(
        "2026-11-29" to 5L, // a Sunday
        "2026-11-30" to 10L,
        "2026-12-02" to 30L,
        "2026-12-03" to 99L, // after today: the phone's clock was set back
    )

    @Test fun aWeekFromMondayHasTheDaysToComeEmpty() {
        assertEquals(listOf(10L, 0L, 30L, null, null, null, null), weekReading(reading, wednesday, DayOfWeek.MONDAY))
    }

    @Test fun aWeekFromSundayTakesInTheSundayBefore() {
        assertEquals(listOf(5L, 10L, 0L, 30L, null, null, null), weekReading(reading, wednesday, DayOfWeek.SUNDAY))
    }

    @Test fun onItsFirstDayOnlyThatDayIsThere() {
        assertEquals(listOf<Long?>(5L) + List<Long?>(6) { null }, weekReading(reading, LocalDate.of(2026, 11, 29), DayOfWeek.SUNDAY))
    }

    @Test
    fun theLastDaysEndToday() {
        val today = LocalDate.of(2026, 12, 22)
        val reading = mapOf("2026-12-22" to 5L, "2026-12-20" to 3L, "2026-12-18" to 9L, "2026-12-23" to 7L)
        assertEquals(listOf(0L, 3L, 0L, 5L), lastDays(reading, today, 4))
    }
}
