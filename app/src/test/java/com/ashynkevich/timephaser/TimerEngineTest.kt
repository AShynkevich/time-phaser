package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.timer.TimerEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerEngineTest {

    private val profile = TimerProfile(
        id = "test",
        name = "Test",
        phases = listOf(
            Phase("a", "A", 3 * 60),
            Phase("b", "B", 3 * 60),
            Phase("c", "C", 10 * 60),
        ),
    )

    private fun at(elapsedSec: Long) = TimerEngine.snapshot(profile, elapsedSec * 1000)

    @Test
    fun `starts on first phase`() {
        val snapshot = at(0)
        assertEquals(0, snapshot.currentPhaseIndex)
        assertEquals(180L, snapshot.remainingInCurrentSec)
        assertEquals(PhaseStatus.RUNNING, snapshot.statuses[0])
        assertEquals(PhaseStatus.UPCOMING, snapshot.statuses[1])
        assertEquals(PhaseStatus.UPCOMING, snapshot.statuses[2])
        assertFalse(snapshot.isFinished)
    }

    @Test
    fun `exact boundary advances to next phase`() {
        val snapshot = at(180)
        assertEquals(1, snapshot.currentPhaseIndex)
        assertEquals(180L, snapshot.remainingInCurrentSec)
        assertEquals(PhaseStatus.COMPLETED, snapshot.statuses[0])
        assertEquals(PhaseStatus.RUNNING, snapshot.statuses[1])
    }

    @Test
    fun `just before boundary stays on phase`() {
        val snapshot = at(179)
        assertEquals(0, snapshot.currentPhaseIndex)
        assertEquals(1L, snapshot.remainingInCurrentSec)
    }

    @Test
    fun `missed tick jumps over a fully elapsed phase`() {
        // One tick late by more than a whole 3-minute phase should still land correctly.
        val snapshot = at(400)
        assertEquals(2, snapshot.currentPhaseIndex)
        assertEquals(560L, snapshot.remainingInCurrentSec)
        assertEquals(PhaseStatus.COMPLETED, snapshot.statuses[0])
        assertEquals(PhaseStatus.COMPLETED, snapshot.statuses[1])
    }

    @Test
    fun `warning starts inside final ten percent`() {
        val warningZone = TimerProfile(
            id = "warn",
            name = "Warn",
            phases = listOf(Phase("only", "Only", 300)),
        )
        val before = TimerEngine.snapshot(warningZone, 269 * 1000)
        assertEquals(31L, before.remainingInCurrentSec)
        assertEquals(PhaseStatus.RUNNING, before.statuses[0])

        val inside = TimerEngine.snapshot(warningZone, 270 * 1000)
        assertEquals(30L, inside.remainingInCurrentSec)
        assertEquals(PhaseStatus.WARNING, inside.statuses[0])
    }

    @Test
    fun `warning window has a one second floor`() {
        val short = TimerProfile(
            id = "short",
            name = "Short",
            phases = listOf(Phase("only", "Only", 5)),
        )
        assertEquals(PhaseStatus.RUNNING, TimerEngine.snapshot(short, 0).statuses[0])
        assertEquals(PhaseStatus.WARNING, TimerEngine.snapshot(short, 4 * 1000).statuses[0])
    }

    @Test
    fun `finishes exactly at total duration`() {
        val totalSec = profile.totalDurationSec.toLong()
        val snapshot = TimerEngine.snapshot(profile, totalSec * 1000)
        assertTrue(snapshot.isFinished)
        assertEquals(-1, snapshot.currentPhaseIndex)
        assertEquals(0L, snapshot.totalRemainingSec)
        assertTrue(snapshot.statuses.all { it == PhaseStatus.COMPLETED })
    }

    @Test
    fun `total remaining counts down`() {
        val totalSec = profile.totalDurationSec.toLong()
        assertEquals(totalSec - 100, at(100).totalRemainingSec)
    }

    @Test
    fun `empty profile is finished`() {
        val empty = TimerProfile("empty", "Empty", emptyList())
        val snapshot = TimerEngine.snapshot(empty, 0)
        assertTrue(snapshot.isFinished)
        assertTrue(snapshot.statuses.isEmpty())
    }
}
