package com.ashynkevich.timephaser.ui.session

import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.timer.Clock

/** Session fields recovered from [ActiveSessionStore]. */
internal data class RestoredSession(
    val lifecycle: SessionLifecycle,
    val accumulatedMs: Long,
    val segmentStartMs: Long?,
    val elapsedMs: Long,
)

/** Translates between the live session fields and the persisted [SavedSession]. */
internal class SessionPersistence(
    private val store: ActiveSessionStore,
    private val clock: Clock,
) {

    fun restore(profile: TimerProfile?, profileId: String): RestoredSession? {
        val saved = store.activeSession.value ?: return null
        if (profile == null) {
            if (saved.profileId == profileId) store.clear()
            return null
        }
        if (saved.profileId != profileId) return null

        val totalMs = profile.totalDurationSec * 1000L
        return when (saved.state) {
            PersistedSessionState.PAUSED -> {
                val clamped = saved.accumulatedMs.coerceIn(0L, totalMs)
                RestoredSession(SessionLifecycle.PAUSED, clamped, null, clamped)
            }

            PersistedSessionState.RUNNING -> restoreRunning(saved, totalMs)
        }
    }

    private fun restoreRunning(saved: SavedSession, totalMs: Long): RestoredSession? {
        val start = saved.segmentStartElapsedMs
        if (start == null || start > clock.nowMs()) {
            // Missing or invalid timeline (e.g. device rebooted): drop the session.
            store.clear()
            return null
        }
        val elapsed = saved.accumulatedMs + (clock.nowMs() - start)
        if (elapsed >= totalMs) {
            store.clear()
            return RestoredSession(SessionLifecycle.FINISHED, totalMs, null, totalMs)
        }
        return RestoredSession(
            lifecycle = SessionLifecycle.RUNNING,
            accumulatedMs = saved.accumulatedMs,
            segmentStartMs = start,
            elapsedMs = elapsed,
        )
    }

    fun persist(
        profile: TimerProfile?,
        lifecycle: SessionLifecycle,
        accumulatedMs: Long,
        segmentStartMs: Long?,
    ) {
        when {
            profile == null -> store.clear()
            lifecycle == SessionLifecycle.RUNNING && segmentStartMs != null -> store.save(
                SavedSession(
                    profileId = profile.id,
                    state = PersistedSessionState.RUNNING,
                    accumulatedMs = accumulatedMs,
                    segmentStartElapsedMs = segmentStartMs,
                ),
            )

            lifecycle == SessionLifecycle.PAUSED -> store.save(
                SavedSession(
                    profileId = profile.id,
                    state = PersistedSessionState.PAUSED,
                    accumulatedMs = accumulatedMs,
                    segmentStartElapsedMs = null,
                ),
            )

            else -> store.clear()
        }
    }
}
