/*
 * HomeFormat.kt
 * Module: :feature:home   ·   Work package: WP-11
 *
 * Text helpers for Bosh sahifa (pure Kotlin, unit-testable).
 */
package uz.asos.feature.home.ui

import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val apiTime: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

/**
 * "hozirgina", "5 daqiqa oldin", "2 soat oldin", "3 kun oldin", or "12.11.2026".
 * [utc] is the API format "YYYY-MM-DD HH:MM:SS" (UTC).
 */
internal fun relativeTimeUz(utc: String?, nowMillis: Long = System.currentTimeMillis()): String? {
    if (utc.isNullOrBlank()) return null
    val time = try {
        LocalDateTime.parse(utc.trim().take(19), apiTime)
    } catch (_: DateTimeParseException) {
        return null
    }
    val thenMillis = time.toInstant(ZoneOffset.UTC).toEpochMilli()
    val minutes = ((nowMillis - thenMillis) / 60_000L).coerceAtLeast(0)
    return when {
        minutes < 1 -> "hozirgina"
        minutes < 60 -> "$minutes daqiqa oldin"
        minutes < 24 * 60 -> "${minutes / 60} soat oldin"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)} kun oldin"
        else -> "%02d.%02d.%d".format(time.dayOfMonth, time.monthValue, time.year)
    }
}

/** API difficulty → label. */
internal fun difficultyLabelUz(value: String?): String? = when (value?.lowercase()) {
    null, "" -> null
    "boshlangich" -> "Boshlang‘ich"
    "orta" -> "O‘rta"
    "murakkab" -> "Murakkab"
    else -> value
}
