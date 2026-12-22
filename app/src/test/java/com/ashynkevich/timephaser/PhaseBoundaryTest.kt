package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.timer.PhaseBoundary
import com.ashynkevich.timephaser.domain.timer.phaseBoundariesAfter
import org.junit.Assert.assertEquals
import org.junit.Test

class PhaseBoundaryTest {

    private val profile = TimerProfile(
        id = "p",
        name = "P",
        phases = listOf(
            Phase("a", "A", 60),
            Phase("b", "B", 120),
        ),
    )

    @Test
    fun `lists all future boundaries with next phase names`() {
        assertEquals(
            listOf(PhaseBoundary(60_000, "B"), PhaseBoundary(180_000, null)),
            phaseBoundariesAfter(profile, 0),
        )
    }

    @Test
    fun `elapsed exactly at a boundary skips it`() {
        assertEquals(
            listOf(PhaseBoundary(180_000, null)),
            phaseBoundariesAfter(profile, 60_000),
        )
    }

    @Test
    fun `just before a boundary keeps it`() {
        assertEquals(
            listOf(PhaseBoundary(60_000, "B"), PhaseBoundary(180_000, null)),
            phaseBoundariesAfter(profile, 59_999),
        )
    }

    @Test
    fun `finished session has no boundaries`() {
        assertEquals(emptyList<PhaseBoundary>(), phaseBoundariesAfter(profile, 180_000))
    }

    @Test
    fun `empty profile has no boundaries`() {
        val empty = TimerProfile("e", "Empty", emptyList())
        assertEquals(emptyList<PhaseBoundary>(), phaseBoundariesAfter(empty, 0))
    }
}
