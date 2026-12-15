package com.ashynkevich.timephaser.ui.editor

import com.ashynkevich.timephaser.ui.util.parseMinutesToSeconds

/** Live problem shown under one phase duration field. */
enum class PhaseDurationError {
    INVALID,
    EXCEEDS,
}

/**
 * Per-phase live validation: an unparsable duration is [PhaseDurationError.INVALID]; when the
 * fact session time exceeds the planned session time, every valid phase is
 * [PhaseDurationError.EXCEEDS] so the overrun is visible on the fields the user is editing.
 * Blank durations stay neutral while the user is still typing.
 */
fun EditorUiState.phaseDurationErrors(): List<PhaseDurationError?> {
    val plannedSec = parseMinutesToSeconds(sessionTimeText)
    val isOverSessionTime = plannedSec != null && actualDurationSec > plannedSec
    return phases.map { phase ->
        val seconds = parseMinutesToSeconds(phase.durationText)
        when {
            phase.durationText.isBlank() -> null
            seconds == null -> PhaseDurationError.INVALID
            isOverSessionTime -> PhaseDurationError.EXCEEDS
            else -> null
        }
    }
}
