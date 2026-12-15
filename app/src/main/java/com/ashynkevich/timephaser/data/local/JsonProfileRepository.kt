package com.ashynkevich.timephaser.data.local

import com.ashynkevich.timephaser.data.DefaultProfiles
import com.ashynkevich.timephaser.data.ProfileRepository
import com.ashynkevich.timephaser.domain.model.TimerProfile
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * File-backed profile store. Profiles are serialized to a single JSON file in the
 * app's private storage. Kept behind [ProfileRepository] so a DataStore/Room
 * implementation can replace it without touching the UI.
 */
class JsonProfileRepository(
    private val file: File,
    private val scope: CoroutineScope,
) : ProfileRepository {

    private val _profiles = MutableStateFlow(loadOrSeed())
    override fun observeProfiles(): StateFlow<List<TimerProfile>> = _profiles.asStateFlow()

    override fun get(profileId: String): TimerProfile? =
        _profiles.value.firstOrNull { it.id == profileId }

    override suspend fun upsert(profile: TimerProfile) {
        val current = _profiles.value
        val index = current.indexOfFirst { it.id == profile.id }
        val updated = if (index >= 0) {
            current.toMutableList().apply { this[index] = profile }
        } else {
            current + profile
        }
        _profiles.value = updated
        persist(updated)
    }

    override suspend fun delete(profileId: String) {
        val updated = _profiles.value.filterNot { it.id == profileId }
        _profiles.value = updated
        persist(updated)
    }

    private fun loadOrSeed(): List<TimerProfile> {
        val loaded = runCatching {
            if (file.exists()) ProfileJson.decode(file.readText()) else emptyList()
        }.getOrDefault(emptyList())

        if (loaded.isNotEmpty()) return loaded

        val seeded = DefaultProfiles.all
        runCatching { file.writeText(ProfileJson.encode(seeded)) }
        return seeded
    }

    private suspend fun persist(profiles: List<TimerProfile>) = withContext(Dispatchers.IO) {
        runCatching { file.writeText(ProfileJson.encode(profiles)) }
        Unit
    }
}
