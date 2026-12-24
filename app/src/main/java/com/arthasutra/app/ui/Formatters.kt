package com.arthasutra.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/**
 * WCAG AA theme-aware semantic accent colors so icons & pills stay crisp in both Light and Dark mode.
 */
data class SemanticColors(
    val blue: Color,
    val green: Color,
    val red: Color,
    val amber: Color,
    val orange: Color,
    val purple: Color,
    val slate: Color,
)

@Composable
fun semanticColors(): SemanticColors {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        SemanticColors(
            blue = Color(0xFF38BDF8),
            green = Color(0xFF34D399),
            red = Color(0xFFF87171),
            amber = Color(0xFFFBBF24),
            orange = Color(0xFFFB923C),
            purple = Color(0xFFA78BFA),
            slate = Color(0xFF94A3B8),
        )
    } else {
        SemanticColors(
            blue = Color(0xFF0369A1),
            green = Color(0xFF047857),
            red = Color(0xFFB91C1C),
            amber = Color(0xFFB45309),
            orange = Color(0xFFC2410C),
            purple = Color(0xFF6D28D9),
            slate = Color(0xFF475569),
        )
    }
}

/**
 * Format an amount with Indian digit grouping (e.g. 1234567.5 -> "₹12,34,567.50").
 */
fun formatInr(amount: Double, decimals: Int = 2): String {
    if (amount.isNaN() || amount.isInfinite()) return "—"
    val negative = amount < 0.0
    val absVal = abs(amount)
    val pattern = if (decimals > 0) "0." + "0".repeat(decimals) else "0"
    val df = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
    val formatted = df.format(absVal)
    val parts = formatted.split(".")
    val intPart = parts[0]
    val grouped = if (intPart.length <= 3) {
        intPart
    } else {
        val last3 = intPart.takeLast(3)
        val rest = intPart.dropLast(3)
        val restGrouped = rest.reversed().chunked(2).joinToString(",").reversed()
        "$restGrouped,$last3"
    }
    val decSuffix = if (parts.size > 1) ".${parts[1]}" else ""
    return "${if (negative) "-" else ""}₹$grouped$decSuffix"
}

/**
 * Convert an ISO-8601 UTC timestamp (e.g. "2026-12-24T15:00:00Z") to a friendly label
 * like "24 Dec 2026, 8:30 PM" in the given zone (defaults to device/IST-friendly display).
 */
fun formatFriendlyTimestamp(iso: String, zoneId: ZoneId = ZoneId.of("Asia/Kolkata")): String {
    val clean = iso.trim()
    if (clean.isBlank()) return ""
    return runCatching {
        val instant = Instant.parse(clean)
        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH).withZone(zoneId)
        fmt.format(instant)
    }.getOrElse {
        clean.take(19).replace("T", " ")
    }
}
