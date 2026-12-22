package com.ashynkevich.timephaser.platform

import android.content.Context
import com.ashynkevich.timephaser.domain.timer.PhaseBoundary
import org.json.JSONArray
import org.json.JSONObject

/** Persists pending phase boundaries so the alarm receiver can alert and reschedule. */
class PhaseAlarmStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(boundaries: List<PhaseBoundary>) {
        val array = JSONArray()
        boundaries.forEach { boundary ->
            array.put(
                JSONObject()
                    .put("at", boundary.atElapsedMs)
                    .put("name", boundary.nextPhaseName ?: JSONObject.NULL),
            )
        }
        prefs.edit().putString(KEY_BOUNDARIES, array.toString()).apply()
    }

    fun load(): List<PhaseBoundary> {
        val raw = prefs.getString(KEY_BOUNDARIES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val obj = array.getJSONObject(index)
                PhaseBoundary(
                    atElapsedMs = obj.getLong("at"),
                    nextPhaseName = if (obj.isNull("name")) null else obj.getString("name"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun clear() = save(emptyList())

    private companion object {
        const val PREFS_NAME = "phase_alarm_store"
        const val KEY_BOUNDARIES = "boundaries"
    }
}
