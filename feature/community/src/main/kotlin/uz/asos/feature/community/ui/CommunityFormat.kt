/*
 * CommunityFormat.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Text helpers (pure Kotlin, unit-testable).
 */
package uz.asos.feature.community.ui

import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val apiTime: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

/**
 * Feed style: "hozir", "15 daq", "2 soat", "kecha", "3 kun", or "12.11.2026".
 * With [withAgo] = true (post header): "2 soat oldin", "kecha", …
 */
internal fun timeAgoUz(utc: String?, nowMillis: Long = System.currentTimeMillis(), withAgo: Boolean = false): String? {
    if (utc.isNullOrBlank()) return null
    val time = try {
        LocalDateTime.parse(utc.trim().take(19), apiTime)
    } catch (_: DateTimeParseException) {
        return null
    }
    val minutes = ((nowMillis - time.toInstant(ZoneOffset.UTC).toEpochMilli()) / 60_000L).coerceAtLeast(0)
    val ago = if (withAgo) " oldin" else ""
    return when {
        minutes < 1 -> "hozirgina"
        minutes < 60 -> "$minutes daq$ago"
        minutes < 24 * 60 -> "${minutes / 60} soat$ago"
        minutes < 48 * 60 -> "kecha"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)} kun$ago"
        else -> "%02d.%02d.%d".format(time.dayOfMonth, time.monthValue, time.year)
    }
}

/** 2400 → "2,4 ming", 950 → "950". */
internal fun compactCountUz(value: Int): String = when {
    value >= 1_000_000 -> formatOneDecimal(value / 1_000_000.0) + " mln"
    value >= 1_000 -> formatOneDecimal(value / 1_000.0) + " ming"
    else -> value.toString()
}

private fun formatOneDecimal(value: Double): String {
    val rounded = Math.round(value * 10) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString().replace('.', ',')
}
