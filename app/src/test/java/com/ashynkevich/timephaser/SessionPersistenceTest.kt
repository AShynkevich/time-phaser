package com.ashynkevich.timephaser

import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.timer.Clock
import com.ashynkevich.timephaser.ui.session.ActiveSessionStore
import com.ashynkevich.timephaser.ui.session.PersistedSessionState
import com.ashynkevich.timephaser.ui.session.SavedSession
import com.ashynkevich.timephaser.ui.session.SessionLifecycle
import com.ashynkevich.timephaser.ui.session.SessionPersistence
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionPersistenceTest {

    private val store = FakeStore()
    private var now = 100_000L
    private val persistence = SessionPersistence(store, Clock { now })
    private val profile = TimerProfile(
        id = "p",
        name = "P",
        phases = listOf(Phase("a", "A", 60), Phase("b", "B", 60)),
    )

    @Test
    fun `restores a running session with elapsed time while the process was dead`() {
        val start = now - 30_000L
        store.activeSession.value = SavedSession(
            "p",
            PersistedSessionState.RUNNING,
            0L,
            start,
        )

        val restored = persistence.restore(profile, "p")

        assertEquals(SessionLifecycle.RUNNING, restored?.lifecycle)
        assertEquals(30_000L, restored?.elapsedMs)
        assertEquals(start, restored?.segmentStartMs)
    }

    @Test
    fun `restores a paused session with frozen time`() {
        store.activeSession.value = SavedSession(
            "p",
            PersistedSessionState.PAUSED,
            45_000L,
            null,
        )

        val restored = persistence.restore(profile, "p")

        assertEquals(SessionLifecycle.PAUSED, restored?.lifecycle)
        assertEquals(45_000L, restored?.accumulatedMs)
        assertNull(restored?.segmentStartMs)
    }

    @Test
    fun `session that finished while dead is reported finished and cleared`() {
        store.activeSession.value = SavedSession(
            "p",
            PersistedSessionState.RUNNING,
            0L,
            now - 130_000L,
        )

        val restored = persistence.restore(profile, "p")

        assertEquals(SessionLifecycle.FINISHED, restored?.lifecycle)
        assertNull(store.activeSession.value)
    }

    @Test
    fun `timeline from before a device reboot is discarded`() {
        store.activeSession.value = SavedSession(
            "p",
            PersistedSessionState.RUNNING,
            0L,
            now + 5_000L,
        )

        assertNull(persistence.restore(profile, "p"))
        assertNull(store.activeSession.value)
    }

    @Test
    fun `session for another profile is ignored`() {
        store.activeSession.value = SavedSession(
            "other",
            PersistedSessionState.RUNNING,
            0L,
            now - 1_000L,
        )

        assertNull(persistence.restore(profile, "p"))
    }

    @Test
    fun `persist writes running and paused states and clears idle`() {
        persistence.persist(profile, SessionLifecycle.RUNNING, 10_000L, now - 5_000L)
        assertEquals(PersistedSessionState.RUNNING, store.activeSession.value?.state)
        assertEquals(now - 5_000L, store.activeSession.value?.segmentStartElapsedMs)

        persistence.persist(profile, SessionLifecycle.PAUSED, 20_000L, null)
        assertEquals(PersistedSessionState.PAUSED, store.activeSession.value?.state)
        assertNull(store.activeSession.value?.segmentStartElapsedMs)

        persistence.persist(profile, SessionLifecycle.IDLE, 0L, null)
        assertNull(store.activeSession.value)
    }

    private class FakeStore : ActiveSessionStore {
        override val activeSession = MutableStateFlow<SavedSession?>(null)
        override fun save(session: SavedSession) {
            activeSession.value = session
        }

        override fun clear() {
            activeSession.value = null
        }
    }
}
