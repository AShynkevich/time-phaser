package com.ashynkevich.timephaser.ui.util

import kotlin.math.roundToInt

/**
 * Parses minutes text (dot or comma decimals) into a positive number of seconds,
 * or returns null when the text is not a valid positive duration.
 */
fun parseMinutesToSeconds(text: String): Int? {
    val minutes = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
    if (minutes <= 0.0) return null
    return (minutes * 60).roundToInt().takeIf { it > 0 }
}

/** Formats seconds back into minutes input text, dropping a trailing ".0". */
fun minutesToInputText(durationSec: Int): String {
    val minutes = durationSec / 60.0
    return if (minutes % 1.0 == 0.0) minutes.toInt().toString() else minutes.toString()
}
