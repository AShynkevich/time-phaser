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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
    onPhaseNameChange: (String, String) -> Unit,
    onPhaseDurationChange: (String, String) -> Unit,
    onAddPhase: () -> Unit,
    onRemovePhase: (String) -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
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

@Composable
private fun PhaseEditorCard(
    phase: PhaseDraft,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onNameChange: (String) -> Unit,
    onDurationChange: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = phase.name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.phase_name)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = phase.durationText,
                    onValueChange = onDurationChange,
                    label = { Text(stringResource(R.string.duration_minutes)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(110.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Text(stringResource(R.string.move_up))
                }
                TextButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Text(stringResource(R.string.move_down))
                }
                TextButton(onClick = onRemove) {
                    Text(stringResource(R.string.remove_phase))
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
}

@Preview(showBackground = true)
@Composable
private fun ProfileEditorPreview() {
    TimePhaserTheme(dynamicColor = false) {
        ProfileEditorContent(
            state = EditorUiState(
                isNew = true,
                name = "Assessment session",
                phases = listOf(
                    PhaseDraft("1", "Head intro", "3"),
                    PhaseDraft("2", "Presentation", "3"),
                ),
            ),
            onNameChange = {},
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
