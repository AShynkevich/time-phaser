package com.ashynkevich.timephaser.domain.timer

/** Abstraction over a monotonic clock so timing logic is unit-testable. */
fun interface Clock {
    fun nowMs(): Long
}
