package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.ui.util.minutesToInputText
import com.ashynkevich.timephaser.ui.util.parseMinutesToSeconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DurationInputTest {

    @Test
    fun `parses whole and decimal minutes`() {
        assertEquals(180, parseMinutesToSeconds("3"))
        assertEquals(90, parseMinutesToSeconds("1.5"))
        assertEquals(90, parseMinutesToSeconds("1,5"))
        assertEquals(30, parseMinutesToSeconds(" 0.5 "))
    }

    @Test
    fun `rejects invalid durations`() {
        assertNull(parseMinutesToSeconds(""))
        assertNull(parseMinutesToSeconds("0"))
        assertNull(parseMinutesToSeconds("-1"))
        assertNull(parseMinutesToSeconds("abc"))
        assertNull(parseMinutesToSeconds("0.001"))
    }

    @Test
    fun `formats minutes input text without trailing zero`() {
        assertEquals("3", minutesToInputText(180))
        assertEquals("1.5", minutesToInputText(90))
        assertEquals("0.5", minutesToInputText(30))
    }
}
