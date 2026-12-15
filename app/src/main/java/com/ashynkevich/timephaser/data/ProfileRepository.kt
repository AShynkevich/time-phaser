package com.ashynkevich.timephaser.data

import com.ashynkevich.timephaser.domain.model.TimerProfile
import kotlinx.coroutines.flow.StateFlow

/** Source of truth for stored timer profiles. */
interface ProfileRepository {
    fun observeProfiles(): StateFlow<List<TimerProfile>>

    fun get(profileId: String): TimerProfile?

    suspend fun upsert(profile: TimerProfile)

    suspend fun delete(profileId: String)
}
