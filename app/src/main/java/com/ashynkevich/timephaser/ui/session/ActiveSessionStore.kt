package com.ashynkevich.timephaser.ui.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class PersistedSessionState { RUNNING, PAUSED }

data class SavedSession(
    val profileId: String,
    val state: PersistedSessionState,
    val accumulatedMs: Long,
    val segmentStartElapsedMs: Long?,
)

/** Stores the single active session so it survives process death. */
interface ActiveSessionStore {
    val activeSession: StateFlow<SavedSession?>

    fun save(session: SavedSession)

    fun clear()
}

/** No-op store used by tests and previews. */
object NoActiveSessionStore : ActiveSessionStore {
    override val activeSession: StateFlow<SavedSession?> = MutableStateFlow(null)

    override fun save(session: SavedSession) = Unit

    override fun clear() = Unit
}
