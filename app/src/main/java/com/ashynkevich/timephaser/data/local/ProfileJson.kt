package com.ashynkevich.timephaser.data.local

import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.TimerProfile
import org.json.JSONArray
import org.json.JSONObject

/** Minimal JSON encoding for profiles, built on Android's bundled org.json. */
object ProfileJson {

    fun encode(profiles: List<TimerProfile>): String {
        val array = JSONArray()
        profiles.forEach { profile ->
            val phases = JSONArray()
            profile.phases.forEach { phase ->
                phases.put(
                    JSONObject()
                        .put("id", phase.id)
                        .put("name", phase.name)
                        .put("durationSec", phase.durationSec),
                )
            }
            array.put(
                JSONObject()
                    .put("id", profile.id)
                    .put("name", profile.name)
                    .put("sessionDurationSec", profile.sessionDurationSec)
                    .put("phases", phases),
            )
        }
        return array.toString()
    }

    fun decode(json: String): List<TimerProfile> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        val profiles = ArrayList<TimerProfile>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val phaseArray = obj.optJSONArray("phases") ?: JSONArray()
            val phases = ArrayList<Phase>(phaseArray.length())
            for (j in 0 until phaseArray.length()) {
                val phaseObj = phaseArray.getJSONObject(j)
                phases.add(
                    Phase(
                        id = phaseObj.getString("id"),
                        name = phaseObj.getString("name"),
                        durationSec = phaseObj.getInt("durationSec"),
                    ),
                )
            }
            profiles.add(
                TimerProfile(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    phases = phases,
                    // Older saved profiles have no planned session time: fall back to their fact total.
                    sessionDurationSec = obj.optInt("sessionDurationSec", phases.sumOf { it.durationSec }),
                ),
            )
        }
        return profiles
    }
}
