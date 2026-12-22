package com.ashynkevich.timephaser.domain.timer

import com.ashynkevich.timephaser.domain.model.TimerProfile

/** A future phase transition: the phase that starts at [atElapsedMs], or null for session completion. */
data class PhaseBoundary(
    val atElapsedMs: Long,
    val nextPhaseName: String?,
)

/** Returns all phase boundaries strictly after [elapsedMs], in order. */
fun phaseBoundariesAfter(profile: TimerProfile, elapsedMs: Long): List<PhaseBoundary> {
    var cumulative = 0L
    val result = ArrayList<PhaseBoundary>()
    profile.phases.forEachIndexed { index, phase ->
        cumulative += phase.durationSec * 1000L
        if (cumulative > elapsedMs) {
            result.add(PhaseBoundary(cumulative, profile.phases.getOrNull(index + 1)?.name))
        }
    }
    return result
}
