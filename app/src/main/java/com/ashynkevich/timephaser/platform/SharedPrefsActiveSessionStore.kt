package com.ashynkevich.timephaser.platform

import android.content.Context
import com.ashynkevich.timephaser.ui.session.ActiveSessionStore
import com.ashynkevich.timephaser.ui.session.PersistedSessionState
import com.ashynkevich.timephaser.ui.session.SavedSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** SharedPreferences-backed active session store (single active session). */
class SharedPrefsActiveSessionStore(context: Context) : ActiveSessionStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _activeSession = MutableStateFlow(readSession())

    override val activeSession: StateFlow<SavedSession?> = _activeSession.asStateFlow()

    override fun save(session: SavedSession) {
        prefs.edit()
            .putString(KEY_PROFILE_ID, session.profileId)
            .putString(KEY_STATE, session.state.name)
            .putLong(KEY_ACCUMULATED_MS, session.accumulatedMs)
            .putLong(KEY_SEGMENT_START_MS, session.segmentStartElapsedMs ?: NO_SEGMENT)
            .apply()
        _activeSession.value = session
    }

    override fun clear() {
        prefs.edit().clear().apply()
        _activeSession.value = null
    }

    private fun readSession(): SavedSession? {
        val profileId = prefs.getString(KEY_PROFILE_ID, null) ?: return null
        val state = runCatching {
            PersistedSessionState.valueOf(prefs.getString(KEY_STATE, null).orEmpty())
        }.getOrNull() ?: return null
        val accumulatedMs = prefs.getLong(KEY_ACCUMULATED_MS, 0L)
        val segmentStart = prefs.getLong(KEY_SEGMENT_START_MS, NO_SEGMENT)
        return SavedSession(
            profileId = profileId,
            state = state,
            accumulatedMs = accumulatedMs,
            segmentStartElapsedMs = segmentStart.takeIf { it >= 0L },
        )
    }

    private companion object {
        const val PREFS_NAME = "active_session_store"
        const val KEY_PROFILE_ID = "profile_id"
        const val KEY_STATE = "state"
        const val KEY_ACCUMULATED_MS = "accumulated_ms"
        const val KEY_SEGMENT_START_MS = "segment_start_ms"
        const val NO_SEGMENT = -1L
    }
}
