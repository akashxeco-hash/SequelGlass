package com.sequelglass.app.core.util

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateUtils {
    private val displayFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    fun daysUntil(date: LocalDate, referenceDate: LocalDate = LocalDate.now()): Long {
        return ChronoUnit.DAYS.between(referenceDate, date)
    }

    fun formatCountdown(date: LocalDate, referenceDate: LocalDate = LocalDate.now()): String {
        val days = daysUntil(date, referenceDate)
        return when {
            days < 0 -> "Out now"
            days == 0L -> "Today"
            days == 1L -> "Tomorrow"
            days <= 60L -> "In $days days"
            else -> date.format(displayFormatter)
        }
    }

    fun formatShortDate(date: LocalDate): String = date.format(displayFormatter)

    fun calculateAge(birthDate: LocalDate, referenceDate: LocalDate = LocalDate.now()): Int {
        return Period.between(birthDate, referenceDate).years
    }
}
