package com.example.timerthrough.ui.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.timerthrough.data.ProfileRepository
import com.example.timerthrough.domain.model.TimerProfile
import com.example.timerthrough.domain.model.duplicated
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileListViewModel(
    private val repository: ProfileRepository,
) : ViewModel() {

    val profiles: StateFlow<List<TimerProfile>> = repository.observeProfiles()

    fun duplicate(profile: TimerProfile, copyName: String) {
        viewModelScope.launch { repository.upsert(profile.duplicated(copyName)) }
    }

    fun delete(profileId: String) {
        viewModelScope.launch { repository.delete(profileId) }
    }

    companion object {
        fun factory(repository: ProfileRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileListViewModel(repository) }
        }
    }
}
