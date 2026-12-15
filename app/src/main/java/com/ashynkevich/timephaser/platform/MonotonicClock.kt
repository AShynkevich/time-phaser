package com.ashynkevich.timephaser.platform

import android.os.SystemClock
import com.ashynkevich.timephaser.domain.timer.Clock

/** Production clock backed by the monotonic uptime clock (unaffected by wall-clock changes). */
object MonotonicClock : Clock {
    override fun nowMs(): Long = SystemClock.elapsedRealtime()
}
