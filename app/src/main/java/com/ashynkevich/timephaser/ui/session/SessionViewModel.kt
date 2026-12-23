package com.ashynkevich.timephaser.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ashynkevich.timephaser.data.ProfileRepository
import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.timer.Clock
import com.ashynkevich.timephaser.domain.timer.TimerEngine
import com.ashynkevich.timephaser.platform.MonotonicClock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Owns the session's timing state.
 *
 * Elapsed time is derived from a monotonic clock in two parts: an accumulated
 * amount plus the current running segment. Ticks only trigger a recomputation;
 * they never accumulate time, so the timer cannot drift and stays correct after
 * pause/resume or a missed tick.
 */
class SessionViewModel(
    profileId: String,
    repository: ProfileRepository,
    private val clock: Clock = MonotonicClock,
    private val feedback: SessionFeedback = NoSessionFeedback,
    private val alarms: SessionAlarmScheduler = NoSessionAlarmScheduler,
    private val sessionStore: ActiveSessionStore = NoActiveSessionStore,
) : ViewModel() {

    private val profile: TimerProfile? = repository.get(profileId)

    private var lifecycle = SessionLifecycle.IDLE
    private var accumulatedMs = 0L
    private var segmentStartMs: Long? = null
    private var tickJob: Job? = null
    private val persistence = SessionPersistence(sessionStore, clock)

    private val _uiState = MutableStateFlow(SessionUiState(profile = profile))
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    init {
        restoreSavedSession(profileId)
        refresh()
    }

    private fun restoreSavedSession(profileId: String) {
        val restored = persistence.restore(profile, profileId) ?: return
        lifecycle = restored.lifecycle
        accumulatedMs = restored.accumulatedMs
        segmentStartMs = restored.segmentStartMs
        if (restored.lifecycle == SessionLifecycle.RUNNING) {
            val p = profile ?: return
            alarms.schedule(p, restored.elapsedMs)
            startTicking()
        }
    }

    private fun persistSession() {
        persistence.persist(profile, lifecycle, accumulatedMs, segmentStartMs)
    }

    fun start() {
        val p = profile ?: return
        if (p.phases.isEmpty()) return
        tickJob?.cancel()
        accumulatedMs = 0L
        segmentStartMs = clock.nowMs()
        lifecycle = SessionLifecycle.RUNNING
        alarms.schedule(p, 0L)
        feedback.onPhaseStarted()
        persistSession()
        startTicking()
        refresh()
    }

    fun pause() {
        if (lifecycle != SessionLifecycle.RUNNING) return
        accumulatedMs = elapsedMs()
        segmentStartMs = null
        lifecycle = SessionLifecycle.PAUSED
        tickJob?.cancel()
        alarms.cancel()
        persistSession()
        refresh()
    }

    fun resume() {
        val p = profile ?: return
        if (lifecycle != SessionLifecycle.PAUSED) return
        segmentStartMs = clock.nowMs()
        lifecycle = SessionLifecycle.RUNNING
        alarms.schedule(p, elapsedMs())
        persistSession()
        startTicking()
        refresh()
    }

    fun reset() {
        tickJob?.cancel()
        accumulatedMs = 0L
        segmentStartMs = null
        lifecycle = SessionLifecycle.IDLE
        alarms.cancel()
        sessionStore.clear()
        refresh()
    }

    /** Jumps to the start of the next phase (staying paused if paused). */
    fun skipNext() {
        val p = profile ?: return
        if (lifecycle != SessionLifecycle.RUNNING && lifecycle != SessionLifecycle.PAUSED) return

        val snapshot = TimerEngine.snapshot(p, elapsedMs())
        if (snapshot.isFinished) return

        val nextStartMs =
            p.phases.take(snapshot.currentPhaseIndex + 1).sumOf { it.durationSec.toLong() } * 1000L
        val totalMs = p.totalDurationSec * 1000L

        if (nextStartMs >= totalMs) {
            accumulatedMs = totalMs
            segmentStartMs = null
            lifecycle = SessionLifecycle.FINISHED
            tickJob?.cancel()
            alarms.cancel()
            sessionStore.clear()
        } else {
            accumulatedMs = nextStartMs
            segmentStartMs = if (lifecycle == SessionLifecycle.RUNNING) clock.nowMs() else null
            if (lifecycle == SessionLifecycle.RUNNING) {
                alarms.schedule(p, elapsedMs())
                feedback.onPhaseStarted()
            } else {
                alarms.cancel()
            }
            persistSession()
        }
        refresh()
    }

    private fun elapsedMs(): Long {
        val segment = segmentStartMs?.let { (clock.nowMs() - it).coerceAtLeast(0L) } ?: 0L
        return accumulatedMs + segment
    }

    private fun startTicking() {
        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (isActive) {
                refresh()
                if (lifecycle != SessionLifecycle.RUNNING) break
                delay(TICK_MS)
            }
        }
    }

    private fun refresh() {
        val p = profile
        if (p == null) {
            _uiState.value = SessionUiState(lifecycle = lifecycle)
            return
        }

        if (p.phases.isEmpty()) {
            _uiState.value = SessionUiState(profile = p, lifecycle = SessionLifecycle.FINISHED)
            return
        }

        val snapshot = TimerEngine.snapshot(p, elapsedMs())

        if (snapshot.isFinished && lifecycle == SessionLifecycle.RUNNING) {
            accumulatedMs = p.totalDurationSec * 1000L
            segmentStartMs = null
            lifecycle = SessionLifecycle.FINISHED
            tickJob?.cancel()
            sessionStore.clear()
        }

        val idle = lifecycle == SessionLifecycle.IDLE
        val showRunning = !idle && !snapshot.isFinished
        val statuses = if (idle) List(p.phases.size) { PhaseStatus.UPCOMING } else snapshot.statuses
        val currentIndex = if (showRunning) snapshot.currentPhaseIndex else -1

        val currentPhase = currentIndex.takeIf { it >= 0 }?.let { p.phases[it] }
        val totalRemaining = if (idle) p.totalDurationSec.toLong() else snapshot.totalRemainingSec

        _uiState.value = SessionUiState(
            profile = p,
            statuses = statuses,
            currentPhaseIndex = currentIndex,
            currentPhaseName = currentPhase?.name,
            currentPhaseRemainingSec = if (showRunning) snapshot.remainingInCurrentSec else 0L,
            currentPhaseDurationSec = currentPhase?.durationSec?.toLong() ?: 0L,
            totalRemainingSec = totalRemaining,
            lifecycle = lifecycle,
        )
    }

    override fun onCleared() {
        tickJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val TICK_MS = 250L

        fun factory(
            profileId: String,
            repository: ProfileRepository,
            feedback: SessionFeedback,
            alarms: SessionAlarmScheduler,
            sessionStore: ActiveSessionStore,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SessionViewModel(
                    profileId = profileId,
                    repository = repository,
                    feedback = feedback,
                    alarms = alarms,
                    sessionStore = sessionStore,
                )
            }
        }
    }
}
