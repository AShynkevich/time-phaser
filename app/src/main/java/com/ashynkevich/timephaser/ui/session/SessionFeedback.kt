package com.ashynkevich.timephaser.ui.session

/** Non-visual feedback for session events (sound/vibration). */
fun interface SessionFeedback {
    fun onPhaseStarted()
}

/** Silent implementation used by tests and previews. */
object NoSessionFeedback : SessionFeedback {
    override fun onPhaseStarted() = Unit
}
