package com.ashynkevich.timephaser.ui.session

import com.ashynkevich.timephaser.domain.model.TimerProfile

/** Schedules background phase-boundary alerts for the running session. */
interface SessionAlarmScheduler {
    /** Replaces pending alerts with the boundaries after [elapsedMs] in [profile]. */
    fun schedule(profile: TimerProfile, elapsedMs: Long)

    fun cancel()
}

/** No-op scheduler used by tests and previews. */
object NoSessionAlarmScheduler : SessionAlarmScheduler {
    override fun schedule(profile: TimerProfile, elapsedMs: Long) = Unit

    override fun cancel() = Unit
}
