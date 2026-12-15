package com.ashynkevich.timephaser.domain.model

/**
 * A single phase of a [TimerProfile].
 *
 * @property durationSec length of the phase in seconds; must be greater than zero.
 */
data class Phase(
    val id: String,
    val name: String,
    val durationSec: Int,
)
