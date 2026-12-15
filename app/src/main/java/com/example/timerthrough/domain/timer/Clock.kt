package com.example.timerthrough.domain.timer

/** Abstraction over a monotonic clock so timing logic is unit-testable. */
fun interface Clock {
    fun nowMs(): Long
}
