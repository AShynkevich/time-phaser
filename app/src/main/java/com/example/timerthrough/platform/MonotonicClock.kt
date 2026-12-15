package com.example.timerthrough.platform

import android.os.SystemClock
import com.example.timerthrough.domain.timer.Clock

/** Production clock backed by the monotonic uptime clock (unaffected by wall-clock changes). */
object MonotonicClock : Clock {
    override fun nowMs(): Long = SystemClock.elapsedRealtime()
}
