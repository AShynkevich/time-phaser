package com.ashynkevich.timephaser.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.TimePhaserApplication
import com.ashynkevich.timephaser.ui.theme.TimePhaserTheme
import com.ashynkevich.timephaser.ui.util.parseMinutesToSeconds

@Composable
fun ProfileEditorScreen(
    profileId: String?,
    vmKey: String,
    onDone: () -> Unit,
) {
    val application = LocalContext.current.applicationContext as TimePhaserApplication
    val viewModel: ProfileEditorViewModel = viewModel(
        key = vmKey,
        factory = ProfileEditorViewModel.factory(
            repository = application.container.profileRepository,
            profileId = profileId,
        ),
    )
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onDone)

    ProfileEditorContent(
        state = state,
        onNameChange = viewModel::setName,
        onSessionTimeChange = viewModel::setSessionTime,
        onPhaseNameChange = viewModel::setPhaseName,
        onPhaseDurationChange = viewModel::setPhaseDuration,
        onAddPhase = viewModel::addPhase,
        onRemovePhase = viewModel::removePhase,
        onMoveUp = viewModel::movePhaseUp,
        onMoveDown = viewModel::movePhaseDown,
        onSave = { viewModel.save(onDone) },
        onCancel = onDone,
    )
}

@Composable
private fun ProfileEditorContent(
    state: EditorUiState,
    onNameChange: (String) -> Unit,
    onSessionTimeChange: (String) -> Unit,
    onPhaseNameChange: (String, String) -> Unit,
    onPhaseDurationChange: (String, String) -> Unit,
    onAddPhase: () -> Unit,
    onRemovePhase: (String) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val phaseErrors = state.phaseDurationErrors()
    val sessionTimeInvalid = state.sessionTimeText.isNotBlank() &&
        parseMinutesToSeconds(state.sessionTimeText) == null

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (state.isNew) R.string.new_profile else R.string.edit_profile_title,
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onCancel) {
                    Text(stringResource(R.string.cancel))
                }
                Button(onClick = onSave) {
                    Text(stringResource(R.string.save))
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.profile_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.sessionTimeText,
                    onValueChange = onSessionTimeChange,
                    label = { Text(stringResource(R.string.session_time_minutes)) },
                    singleLine = true,
                    isError = sessionTimeInvalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )

                SessionTimeSummary(state)

                state.error?.let { error ->
                    Text(
                        text = stringResource(error.messageRes()),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                state.phases.forEachIndexed { index, phase ->
                    PhaseEditorCard(
                        phase = phase,
                        durationError = phaseErrors.getOrNull(index),
                        canMoveUp = index > 0,
                        canMoveDown = index < state.phases.lastIndex,
                        onNameChange = { onPhaseNameChange(phase.id, it) },
                        onDurationChange = { onPhaseDurationChange(phase.id, it) },
                        onMoveUp = { onMoveUp(phase.id) },
                        onMoveDown = { onMoveDown(phase.id) },
                        onRemove = { onRemovePhase(phase.id) },
                    )
                }

                TextButton(onClick = onAddPhase) {
                    Text(stringResource(R.string.add_phase))
                }
            }
        }
    }
}

private fun EditorError.messageRes(): Int = when (this) {
    EditorError.NAME_REQUIRED -> R.string.error_name_required
    EditorError.NO_PHASES -> R.string.error_no_phases
    EditorError.PHASE_NAME_REQUIRED -> R.string.error_phase_name_required
    EditorError.DURATION_INVALID -> R.string.error_duration_invalid
    EditorError.SESSION_TIME_INVALID -> R.string.error_session_time_invalid
    EditorError.SESSION_TIME_EXCEEDED -> R.string.error_session_time_exceeded
}

@Preview(showBackground = true)
@Composable
private fun ProfileEditorPreview() {
    TimePhaserTheme(dynamicColor = false) {
        ProfileEditorContent(
            state = EditorUiState(
                isNew = true,
                name = "Assessment session",
                sessionTimeText = "90",
                phases = listOf(
                    PhaseDraft("1", "Head intro", "3"),
                    PhaseDraft("2", "Presentation", "3"),
                ),
            ),
            onNameChange = {},
            onSessionTimeChange = {},
            onPhaseNameChange = { _, _ -> },
            onPhaseDurationChange = { _, _ -> },
            onAddPhase = {},
            onRemovePhase = {},
            onMoveUp = {},
            onMoveDown = {},
            onSave = {},
            onCancel = {},
        )
    }
}
