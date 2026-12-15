package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.ui.util.formatClock
import com.ashynkevich.timephaser.ui.util.formatDurationLabel
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    @Test
    fun `clock formats minutes and seconds`() {
        assertEquals("00:00", formatClock(0))
        assertEquals("00:45", formatClock(45))
        assertEquals("03:00", formatClock(180))
        assertEquals("59:59", formatClock(3599))
    }

    @Test
    fun `clock includes hours when needed`() {
        assertEquals("1:00:00", formatClock(3600))
        assertEquals("1:29:00", formatClock(89 * 60))
    }

    @Test
    fun `duration label handles hours minutes and seconds`() {
        assertEquals("0 min", formatDurationLabel(0))
        assertEquals("30 s", formatDurationLabel(30))
        assertEquals("1 min", formatDurationLabel(60))
        assertEquals("1 min 30 s", formatDurationLabel(90))
        assertEquals("1 h 30 min", formatDurationLabel(90 * 60))
        assertEquals("1 h", formatDurationLabel(3600))
    }
}
