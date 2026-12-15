package com.ashynkevich.timephaser.domain.timer

import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.domain.model.TimerProfile

/**
 * Immutable description of a run at one instant.
 *
 * @property currentPhaseIndex index of the running phase, or -1 when finished/not started.
 * @property isFinished true once elapsed time reaches the profile's total duration.
 */
data class SessionSnapshot(
    val currentPhaseIndex: Int,
    val isFinished: Boolean,
    val elapsedTotalSec: Long,
    val remainingInCurrentSec: Long,
    val totalRemainingSec: Long,
    val statuses: List<PhaseStatus>,
)

/**
 * Pure timing logic: derives the session state from a profile and the total elapsed time.
 *
 * The engine never accumulates time itself. It is a deterministic function of
 * [elapsedMs], so a missed or late tick self-corrects and the timer stays accurate
 * across pause/resume and backgrounding.
 */
object TimerEngine {

    /** Fraction of a phase's duration that counts as the warning window. */
    const val WARNING_RATIO: Double = 0.10

    /** Minimum warning window so very short phases still show a warning predictably. */
    const val MIN_WARNING_SEC: Long = 1L

    fun snapshot(
        profile: TimerProfile,
        elapsedMs: Long,
        warningRatio: Double = WARNING_RATIO,
    ): SessionSnapshot {
        val phases = profile.phases
        val elapsedSec = (elapsedMs / 1000L).coerceAtLeast(0L)
        val totalSec = profile.totalDurationSec.toLong()

        if (phases.isEmpty()) {
            return SessionSnapshot(
                currentPhaseIndex = -1,
                isFinished = true,
                elapsedTotalSec = elapsedSec,
                remainingInCurrentSec = 0L,
                totalRemainingSec = 0L,
                statuses = emptyList(),
            )
        }

        if (elapsedSec >= totalSec) {
            return SessionSnapshot(
                currentPhaseIndex = -1,
                isFinished = true,
                elapsedTotalSec = elapsedSec,
                remainingInCurrentSec = 0L,
                totalRemainingSec = 0L,
                statuses = List(phases.size) { PhaseStatus.COMPLETED },
            )
        }

        // Walk cumulative durations to find the running phase. This tolerates a
        // missed tick that would otherwise skip a short phase.
        var phaseStartSec = 0L
        var index = 0
        for (i in phases.indices) {
            val duration = phases[i].durationSec.toLong()
            if (elapsedSec < phaseStartSec + duration) {
                index = i
                break
            }
            phaseStartSec += duration
        }

        val durationSec = phases[index].durationSec.toLong()
        val remainingSec = (durationSec - (elapsedSec - phaseStartSec)).coerceAtLeast(0L)
        val warningWindow = maxOf(MIN_WARNING_SEC, (durationSec * warningRatio).toLong())
        val isWarning = remainingSec <= warningWindow

        val statuses = List(phases.size) { i ->
            when {
                i < index -> PhaseStatus.COMPLETED
                i > index -> PhaseStatus.UPCOMING
                isWarning -> PhaseStatus.WARNING
                else -> PhaseStatus.RUNNING
            }
        }

        return SessionSnapshot(
            currentPhaseIndex = index,
            isFinished = false,
            elapsedTotalSec = elapsedSec,
            remainingInCurrentSec = remainingSec,
            totalRemainingSec = (totalSec - elapsedSec).coerceAtLeast(0L),
            statuses = statuses,
        )
    }
}
