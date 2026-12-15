package com.ashynkevich.timephaser.ui.util

import java.util.Locale

/** Formats a duration in seconds as mm:ss, or h:mm:ss when at least one hour. */
fun formatClock(totalSeconds: Long): String {
    val seconds = totalSeconds.coerceAtLeast(0L)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, secs)
    }
}

/** Compact human duration, e.g. "45 min", "30 s" or "1 h 30 min". */
fun formatDurationLabel(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    if (seconds == 0) return "0 min"
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    val parts = buildList {
        if (hours > 0) add("$hours h")
        if (minutes > 0) add("$minutes min")
        if (secs > 0) add("$secs s")
    }
    return parts.joinToString(" ")
}
