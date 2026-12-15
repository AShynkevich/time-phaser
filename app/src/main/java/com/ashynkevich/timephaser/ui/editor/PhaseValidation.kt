package com.ashynkevich.timephaser.ui.editor

import com.ashynkevich.timephaser.ui.util.parseMinutesToSeconds

/** Live problem shown under one phase duration field. */
enum class PhaseDurationError {
    INVALID,
    EXCEEDS,
}

/**
 * Per-phase live validation, in list order: an unparsable duration is [PhaseDurationError.INVALID];
 * every valid phase that keeps the running total past the planned session time is
 * [PhaseDurationError.EXCEEDS]. Blank durations stay neutral while the user is still typing.
 */
fun EditorUiState.phaseDurationErrors(): List<PhaseDurationError?> {
    val plannedSec = parseMinutesToSeconds(sessionTimeText)
    var cumulative = 0
    return phases.map { phase ->
        val seconds = parseMinutesToSeconds(phase.durationText)
        val error = when {
            phase.durationText.isBlank() -> null
            seconds == null -> PhaseDurationError.INVALID
            plannedSec != null && cumulative + seconds > plannedSec -> PhaseDurationError.EXCEEDS
            else -> null
        }
        cumulative += seconds ?: 0
        error
    }
}
