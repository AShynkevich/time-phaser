package com.ashynkevich.timephaser.ui.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ashynkevich.timephaser.data.ProfileRepository
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.model.duplicated
import com.ashynkevich.timephaser.ui.session.ActiveSessionStore
import com.ashynkevich.timephaser.ui.session.SavedSession
import com.ashynkevich.timephaser.ui.session.SessionAlarmScheduler
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileListViewModel(
    private val repository: ProfileRepository,
    private val activeSessionStore: ActiveSessionStore,
    private val alarms: SessionAlarmScheduler,
) : ViewModel() {

    val profiles: StateFlow<List<TimerProfile>> = repository.observeProfiles()
    val activeSession: StateFlow<SavedSession?> = activeSessionStore.activeSession

    fun duplicate(profile: TimerProfile, copyName: String) {
        viewModelScope.launch { repository.upsert(profile.duplicated(copyName)) }
    }

    fun delete(profileId: String) {
        if (activeSessionStore.activeSession.value?.profileId == profileId) {
            activeSessionStore.clear()
            alarms.cancel()
        }
        viewModelScope.launch { repository.delete(profileId) }
    }

    companion object {
        fun factory(
            repository: ProfileRepository,
            activeSessionStore: ActiveSessionStore,
            alarms: SessionAlarmScheduler,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileListViewModel(repository, activeSessionStore, alarms) }
        }
    }
}
