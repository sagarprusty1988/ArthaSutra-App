package com.arthasutra.app

import com.arthasutra.app.ui.formatFriendlyTimestamp
import com.arthasutra.app.ui.formatInr
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

class FormattersTest {

    @Test
    fun formatInrUsesIndianCommaGrouping() {
        assertEquals("₹0.00", formatInr(0.0))
        assertEquals("₹999.50", formatInr(999.5))
        assertEquals("₹1,234.56", formatInr(1234.56))
        assertEquals("₹1,23,456.78", formatInr(123456.78))
        assertEquals("₹1,23,45,678.50", formatInr(12345678.5))
        assertEquals("-₹12,345.00", formatInr(-12345.0))
        assertEquals("₹1,25,000", formatInr(125000.4, decimals = 0))
        assertEquals("—", formatInr(Double.NaN))
        assertEquals("—", formatInr(Double.POSITIVE_INFINITY))
    }

    @Test
    fun formatFriendlyTimestampConvertsUtcToIst() {
        val ist = ZoneId.of("Asia/Kolkata")
        assertEquals("24 Dec 2026, 8:30 PM", formatFriendlyTimestamp("2026-12-24T15:00:00Z", ist))
        assertEquals("", formatFriendlyTimestamp(""))
        assertEquals("2026-12-24 15:00:00", formatFriendlyTimestamp("2026-12-24T15:00:00", ist))
    }
}
