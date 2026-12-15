package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.model.duplicated
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ProfileCopyTest {

    private val source = TimerProfile(
        id = "source",
        name = "Assessment session",
        phases = listOf(
            Phase("intro", "Head intro", 180),
            Phase("candidate", "Candidate", 600),
        ),
        sessionDurationSec = 1200,
    )

    @Test
    fun `copy gets a new name and id`() {
        val copy = source.duplicated("Assessment session (copy)")

        assertEquals("Assessment session (copy)", copy.name)
        assertNotEquals(source.id, copy.id)
    }

    @Test
    fun `phases are copied with fresh ids and same content`() {
        val copy = source.duplicated("Copy")

        assertEquals(source.phases.size, copy.phases.size)
        source.phases.zip(copy.phases).forEach { (original, duplicated) ->
            assertNotEquals(original.id, duplicated.id)
            assertEquals(original.name, duplicated.name)
            assertEquals(original.durationSec, duplicated.durationSec)
        }
    }

    @Test
    fun `planned session time is preserved by a copy`() {
        val copy = source.duplicated("Copy")

        assertEquals(1200, copy.sessionDurationSec)
        assertEquals(420, copy.remainingSessionSec)
    }

    @Test
    fun `remaining session time is negative when phases exceed it`() {
        val over = source.copy(sessionDurationSec = 600)

        assertEquals(-180, over.remainingSessionSec)
    }

    @Test
    fun `duplicating does not mutate the source`() {
        val copy = source.duplicated("Copy")

        assertNotEquals(copy.id, source.id)
        assertEquals("source", source.id)
        assertEquals(listOf("intro", "candidate"), source.phases.map { it.id })
    }
}
