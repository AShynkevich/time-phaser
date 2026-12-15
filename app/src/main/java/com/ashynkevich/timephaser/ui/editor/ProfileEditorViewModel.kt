package com.ashynkevich.timephaser.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ashynkevich.timephaser.data.ProfileRepository
import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.ui.util.minutesToInputText
import com.ashynkevich.timephaser.ui.util.parseMinutesToSeconds
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PhaseDraft(
    val id: String,
    val name: String,
    val durationText: String,
)

enum class EditorError {
    NAME_REQUIRED,
    NO_PHASES,
    PHASE_NAME_REQUIRED,
    DURATION_INVALID,
    SESSION_TIME_INVALID,
    SESSION_TIME_EXCEEDED,
}

data class EditorUiState(
    val isNew: Boolean = true,
    val profileId: String? = null,
    val name: String = "",
    val sessionTimeText: String = "",
    val phases: List<PhaseDraft> = emptyList(),
    val error: EditorError? = null,
) {
    /** Fact session time: sum of every phase whose duration parses as valid. */
    val actualDurationSec: Int
        get() = phases.sumOf { parseMinutesToSeconds(it.durationText) ?: 0 }
}

/** First validation failure for the current draft, or null when it can be saved. */
fun EditorUiState.validationError(): EditorError? {
    if (name.isBlank()) return EditorError.NAME_REQUIRED
    if (phases.isEmpty()) return EditorError.NO_PHASES
    if (phases.any { it.name.isBlank() }) return EditorError.PHASE_NAME_REQUIRED
    if (phases.any { parseMinutesToSeconds(it.durationText) == null }) {
        return EditorError.DURATION_INVALID
    }
    val sessionDurationSec = parseMinutesToSeconds(sessionTimeText)
        ?: return EditorError.SESSION_TIME_INVALID
    if (actualDurationSec > sessionDurationSec) return EditorError.SESSION_TIME_EXCEEDED
    return null
}

class ProfileEditorViewModel(
    private val repository: ProfileRepository,
    profileId: String?,
) : ViewModel() {

    private val existing: TimerProfile? = profileId?.let(repository::get)

    private val _uiState = MutableStateFlow(
        EditorUiState(
            isNew = existing == null,
            profileId = existing?.id,
            name = existing?.name.orEmpty(),
            sessionTimeText = existing?.let { minutesToInputText(it.sessionDurationSec) }.orEmpty(),
            phases = existing?.phases?.map { draftOf(it) } ?: listOf(newDraft()),
        ),
    )
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun setName(value: String) = _uiState.update { it.copy(name = value, error = null) }

    fun setSessionTime(value: String) =
        _uiState.update { it.copy(sessionTimeText = value, error = null) }

    fun setPhaseName(id: String, value: String) = updatePhase(id) { it.copy(name = value) }

    fun setPhaseDuration(id: String, value: String) =
        updatePhase(id) { it.copy(durationText = value) }

    fun addPhase() = _uiState.update {
        it.copy(phases = it.phases + newDraft(), error = null)
    }

    fun removePhase(id: String) = _uiState.update {
        it.copy(phases = it.phases.filterNot { phase -> phase.id == id }, error = null)
    }

    fun movePhaseUp(id: String) = move(id, -1)

    fun movePhaseDown(id: String) = move(id, 1)

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val error = state.validationError()
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }

        val phases = state.phases.map { draft ->
            Phase(
                id = draft.id,
                name = draft.name.trim(),
                durationSec = requireNotNull(parseMinutesToSeconds(draft.durationText)),
            )
        }
        val profile = TimerProfile(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = state.name.trim(),
            phases = phases,
            sessionDurationSec = requireNotNull(parseMinutesToSeconds(state.sessionTimeText)),
        )

        viewModelScope.launch {
            repository.upsert(profile)
            onSaved()
        }
    }

    private fun updatePhase(id: String, transform: (PhaseDraft) -> PhaseDraft) {
        _uiState.update { state ->
            state.copy(
                phases = state.phases.map { if (it.id == id) transform(it) else it },
                error = null,
            )
        }
    }

    private fun move(id: String, delta: Int) {
        _uiState.update { state ->
            val index = state.phases.indexOfFirst { it.id == id }
            val target = index + delta
            if (index < 0 || target !in state.phases.indices) return@update state
            val mutable = state.phases.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(target, item)
            state.copy(phases = mutable)
        }
    }

    private fun newDraft(): PhaseDraft =
        PhaseDraft(id = UUID.randomUUID().toString(), name = "", durationText = "")

    private fun draftOf(phase: Phase): PhaseDraft =
        PhaseDraft(
            id = phase.id,
            name = phase.name,
            durationText = minutesToInputText(phase.durationSec),
        )

    companion object {
        fun factory(
            repository: ProfileRepository,
            profileId: String?,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProfileEditorViewModel(repository, profileId) }
        }
    }
}
