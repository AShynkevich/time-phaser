package com.ashynkevich.timephaser.domain.model

/** Visual/derived state of a phase at a given point in a run. */
enum class PhaseStatus {
    /** Phase has not started yet. */
    UPCOMING,

    /** Phase is currently running and has plenty of time left. */
    RUNNING,

    /** Phase is currently running and is in its final warning window. */
    WARNING,

    /** Phase has already finished. */
    COMPLETED,
}
