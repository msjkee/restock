package com.griffith.restock

import com.griffith.restock.data.calendarDate
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpiryTest {
    @Test fun reminderWindowUsesLocalCalendarDays() {
        val lateEvening = GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles")).apply {
            set(2026, Calendar.DECEMBER, 31, 23, 45)
        }
        assertEquals("2027-01-02", calendarDate(2, lateEvening))
        assertEquals("2026-12-31", calendarDate(0, lateEvening))
    }
}
