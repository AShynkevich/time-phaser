package com.ashynkevich.timephaser.domain.model

/**
 * A reusable timer configuration: a named, strictly ordered list of [Phase]s.
 * The list order is the run order and never changes while a session is running.
 *
 * @property sessionDurationSec planned whole-session time; phases must not exceed it.
 */
data class TimerProfile(
    val id: String,
    val name: String,
    val phases: List<Phase>,
    val sessionDurationSec: Int = phases.sumOf { it.durationSec },
) {
    /** Fact session time: the sum of every phase duration. */
    val totalDurationSec: Int get() = phases.sumOf { it.durationSec }

    /** Planned time left uncovered by phases; negative when phases exceed the session time. */
    val remainingSessionSec: Int get() = sessionDurationSec - totalDurationSec
}
