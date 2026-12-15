package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.ui.editor.EditorError
import com.ashynkevich.timephaser.ui.editor.EditorUiState
import com.ashynkevich.timephaser.ui.editor.PhaseDraft
import com.ashynkevich.timephaser.ui.editor.PhaseDurationError
import com.ashynkevich.timephaser.ui.editor.phaseDurationErrors
import com.ashynkevich.timephaser.ui.editor.validationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileValidationTest {

    private fun draft(
        sessionTime: String = "90",
        phases: List<PhaseDraft> = listOf(PhaseDraft("1", "Intro", "3")),
    ) = EditorUiState(
        name = "Session",
        sessionTimeText = sessionTime,
        phases = phases,
    )

    @Test
    fun `valid draft passes`() {
        assertNull(draft().validationError())
    }

    @Test
    fun `phases equal to session time are allowed`() {
        assertNull(draft(sessionTime = "3").validationError())
    }

    @Test
    fun `phases exceeding session time are rejected`() {
        val state = draft(
            sessionTime = "5",
            phases = listOf(
                PhaseDraft("1", "A", "3"),
                PhaseDraft("2", "B", "3"),
            ),
        )
        assertEquals(EditorError.SESSION_TIME_EXCEEDED, state.validationError())
    }

    @Test
    fun `missing or invalid session time is rejected`() {
        assertEquals(EditorError.SESSION_TIME_INVALID, draft(sessionTime = "").validationError())
        assertEquals(EditorError.SESSION_TIME_INVALID, draft(sessionTime = "0").validationError())
    }

    @Test
    fun `actual session time sums only valid phase durations`() {
        val state = draft(
            phases = listOf(
                PhaseDraft("1", "A", "1.5"),
                PhaseDraft("2", "B", "2"),
                PhaseDraft("3", "C", ""),
                PhaseDraft("4", "D", "bad"),
            ),
        )
        assertEquals(210, state.actualDurationSec)
    }

    @Test
    fun `phase duration errors flag invalid text live and ignore blanks`() {
        val state = draft(
            phases = listOf(
                PhaseDraft("1", "A", "abc"),
                PhaseDraft("2", "B", ""),
            ),
        )
        assertEquals(listOf(PhaseDurationError.INVALID, null), state.phaseDurationErrors())
    }

    @Test
    fun `all phases are flagged while the total exceeds the session time`() {
        val state = draft(
            sessionTime = "5",
            phases = listOf(
                PhaseDraft("1", "A", "3"),
                PhaseDraft("2", "B", "3"),
                PhaseDraft("3", "C", "1"),
            ),
        )
        assertEquals(
            listOf(
                PhaseDurationError.EXCEEDS,
                PhaseDurationError.EXCEEDS,
                PhaseDurationError.EXCEEDS,
            ),
            state.phaseDurationErrors(),
        )
    }

    @Test
    fun `an edited earlier phase is highlighted when its increase pushes the total over`() {
        val state = draft(
            sessionTime = "10",
            phases = listOf(
                PhaseDraft("1", "Head intro", "6"),
                PhaseDraft("2", "Presentation", "3"),
                PhaseDraft("3", "Outro", "3"),
            ),
        )
        assertEquals(
            listOf(
                PhaseDurationError.EXCEEDS,
                PhaseDurationError.EXCEEDS,
                PhaseDurationError.EXCEEDS,
            ),
            state.phaseDurationErrors(),
        )
    }

    @Test
    fun `invalid phase text stays invalid while over the session time`() {
        val state = draft(
            sessionTime = "5",
            phases = listOf(
                PhaseDraft("1", "A", "6"),
                PhaseDraft("2", "B", "bad"),
            ),
        )
        assertEquals(
            listOf(PhaseDurationError.EXCEEDS, PhaseDurationError.INVALID),
            state.phaseDurationErrors(),
        )
    }

    @Test
    fun `phases exactly covering session time have no live errors`() {
        val state = draft(
            sessionTime = "5",
            phases = listOf(
                PhaseDraft("1", "A", "2"),
                PhaseDraft("2", "B", "3"),
            ),
        )
        assertEquals(listOf(null, null), state.phaseDurationErrors())
    }

    @Test
    fun `name and empty phases are still validated first`() {
        assertEquals(EditorError.NAME_REQUIRED, EditorUiState().validationError())
        assertEquals(
            EditorError.NO_PHASES,
            EditorUiState(name = "X", sessionTimeText = "10").validationError(),
        )
    }
}
