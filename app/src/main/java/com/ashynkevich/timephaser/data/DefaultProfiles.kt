package com.ashynkevich.timephaser.data

import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.TimerProfile

/** Seed data used the first time the app starts with an empty store. */
object DefaultProfiles {

    val assessmentSession = TimerProfile(
        id = "assessment-session",
        name = "Assessment session",
        phases = listOf(
            Phase(id = "intro", name = "Head intro", durationSec = 3 * 60),
            Phase(id = "presentation", name = "Presentation", durationSec = 3 * 60),
            Phase(id = "candidate", name = "Candidate", durationSec = 10 * 60),
            Phase(id = "expert-1", name = "1st expert", durationSec = 30 * 60),
            Phase(id = "expert-2", name = "2nd expert", durationSec = 20 * 60),
            Phase(id = "expert-3", name = "3rd expert", durationSec = 20 * 60),
            Phase(id = "outro", name = "Outro", durationSec = 3 * 60),
        ),
        sessionDurationSec = 90 * 60,
    )

    val all: List<TimerProfile> = listOf(assessmentSession)
}
