package com.ashynkevich.timephaser.ui.session

import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.domain.model.TimerProfile

/** Lifecycle of a running session. */
enum class SessionLifecycle { IDLE, RUNNING, PAUSED, FINISHED }

/** Immutable snapshot rendered by the session screen. */
data class SessionUiState(
    val profile: TimerProfile? = null,
    val statuses: List<PhaseStatus> = emptyList(),
    val currentPhaseIndex: Int = -1,
    val currentPhaseName: String? = null,
    val currentPhaseRemainingSec: Long = 0L,
    val currentPhaseDurationSec: Long = 0L,
    val totalRemainingSec: Long = 0L,
    val lifecycle: SessionLifecycle = SessionLifecycle.IDLE,
) {
    val isActive: Boolean
        get() = lifecycle == SessionLifecycle.RUNNING || lifecycle == SessionLifecycle.PAUSED
}
