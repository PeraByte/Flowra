package com.koasac.flowra.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateFormatter {

    private val displayFormatter = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val displayFormatterWithYear = SimpleDateFormat("EEE, MMM d · yyyy", Locale.getDefault())
    private val fullFormatter = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())

    /** "Today", "Tomorrow", "Yesterday", or a localized weekday + month/day. */
    fun friendly(millis: Long?): String {
        if (millis == null) return "No due date"
        val target = Calendar.getInstance().apply {
            timeInMillis = millis
            stripTime()
        }
        val today = Calendar.getInstance().apply { stripTime() }
        val diffDays = ((target.timeInMillis - today.timeInMillis) / (24L * 60 * 60 * 1000)).toInt()
        return when (diffDays) {
            0 -> "Today"
            1 -> "Tomorrow"
            -1 -> "Yesterday"
            in 2..6 -> SimpleDateFormat("EEEE", Locale.getDefault()).format(target.time)
            else -> if (target.get(Calendar.YEAR) == today.get(Calendar.YEAR))
                displayFormatter.format(target.time)
            else
                displayFormatterWithYear.format(target.time)
        }
    }

    fun full(millis: Long): String = fullFormatter.format(Date(millis))

    /** True if [millis] is strictly before today (start-of-day local). */
    fun isOverdue(millis: Long?): Boolean {
        if (millis == null) return false
        val target = Calendar.getInstance().apply {
            timeInMillis = millis
            stripTime()
        }
        val today = Calendar.getInstance().apply { stripTime() }
        return target.timeInMillis < today.timeInMillis
    }

    /** Convert a UTC-midnight millis from the Material date picker into local-midnight. */
    fun normalizeUtcMillisToLocal(utcMillis: Long): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val local = Calendar.getInstance().apply {
            clear()
            set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        }
        return local.timeInMillis
    }

    private fun Calendar.stripTime() {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}
