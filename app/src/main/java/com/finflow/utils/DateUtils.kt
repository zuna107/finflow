package com.finflow.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    private val displayMonthDayYear = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    private val displayMonthYear = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

    fun parseIsoOrDefault(isoDate: String, fallback: LocalDate = LocalDate.now()): LocalDate {
        val clean = isoDate.trim().substringBefore("T")
        return try {
            LocalDate.parse(clean, isoFormatter)
        } catch (_: Exception) {
            try {
                LocalDate.parse(clean, displayDayMonthYear)
            } catch (_: Exception) {
                fallback
            }
        }
    }

    fun toIsoString(date: LocalDate): String = date.format(isoFormatter)

    fun formatDayMonthYear(date: LocalDate): String = date.format(displayDayMonthYear)

    fun formatMonthDayYear(date: LocalDate): String = date.format(displayMonthDayYear)

    fun formatMonthYear(year: Int, month: Int): String {
        val date = LocalDate.of(year, month.coerceIn(1, 12), 1)
        return date.format(displayMonthYear)
    }

    fun shortMonthName(monthIndex1To12: Int): String {
        val names = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        return names.getOrElse((monthIndex1To12 - 1).coerceIn(0, 11)) { "Mar" }
    }
}
