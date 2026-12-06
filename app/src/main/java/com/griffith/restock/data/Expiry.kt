package com.griffith.restock.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** ISO calendar dates sort in chronological order and keep their meaning across time zones. */
fun calendarDate(daysFromToday: Int = 0, today: Calendar = Calendar.getInstance()): String {
    val date = today.clone() as Calendar
    date.add(Calendar.DAY_OF_MONTH, daysFromToday)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = date.timeZone }.format(date.time)
}
