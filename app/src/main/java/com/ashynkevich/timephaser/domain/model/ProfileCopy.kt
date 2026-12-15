package com.ashynkevich.timephaser.domain.model

import java.util.UUID

/**
 * Returns a deep copy of the profile under a new name, with fresh ids for the
 * profile and every phase so the copy is independent of the source.
 */
fun TimerProfile.duplicated(
    name: String,
    idProvider: () -> String = { UUID.randomUUID().toString() },
): TimerProfile = copy(
    id = idProvider(),
    name = name,
    phases = phases.map { it.copy(id = idProvider()) },
)
