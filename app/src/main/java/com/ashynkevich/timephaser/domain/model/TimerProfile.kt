package com.ashynkevich.timephaser.domain.model

/**
 * A reusable timer configuration: a named, strictly ordered list of [Phase]s.
 * The list order is the run order and never changes while a session is running.
 */
data class TimerProfile(
    val id: String,
    val name: String,
    val phases: List<Phase>,
) {
    val totalDurationSec: Int get() = phases.sumOf { it.durationSec }
}
