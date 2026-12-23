package com.ashynkevich.timephaser.ui.profiles

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.TimePhaserApplication
import com.ashynkevich.timephaser.data.DefaultProfiles
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.ui.session.SavedSession
import com.ashynkevich.timephaser.ui.theme.TimePhaserTheme

@Composable
fun ProfileListScreen(
    onOpenSession: (String) -> Unit,
    onEditProfile: (String) -> Unit,
    onAddProfile: () -> Unit,
) {
    val application = LocalContext.current.applicationContext as TimePhaserApplication
    val viewModel: ProfileListViewModel = viewModel(
        factory = ProfileListViewModel.factory(
            repository = application.container.profileRepository,
            activeSessionStore = application.container.activeSessionStore,
            alarms = application.container.sessionAlarmScheduler,
        ),
    )
    val profiles by viewModel.profiles.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()

    ProfileListContent(
        profiles = profiles,
        activeSession = activeSession,
        onOpenSession = onOpenSession,
        onEditProfile = onEditProfile,
        onDuplicateProfile = viewModel::duplicate,
        onDeleteProfile = viewModel::delete,
        onAddProfile = onAddProfile,
    )
}

@Composable
private fun ProfileListContent(
    profiles: List<TimerProfile>,
    activeSession: SavedSession? = null,
    onOpenSession: (String) -> Unit,
    onEditProfile: (String) -> Unit,
    onDuplicateProfile: (TimerProfile, String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onAddProfile: () -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<TimerProfile?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    val filteredProfiles = if (query.isBlank()) {
        profiles
    } else {
        val needle = query.trim()
        profiles.filter { it.name.contains(needle, ignoreCase = true) }
    }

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
                    text = stringResource(R.string.profiles),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onAddProfile) {
                    Text(stringResource(R.string.add_profile))
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.search_profiles)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))

            val emptyMessage = when {
                profiles.isEmpty() -> stringResource(R.string.empty_profiles)
                filteredProfiles.isEmpty() -> stringResource(
                    R.string.no_matching_profiles,
                    query.trim(),
                )
                else -> null
            }

            if (emptyMessage != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredProfiles, key = { it.id }) { profile ->
                        ProfileCard(
                            profile = profile,
                            activeState = activeSession
                                ?.takeIf { it.profileId == profile.id }
                                ?.state,
                            onOpen = { onOpenSession(profile.id) },
                            onEdit = { onEditProfile(profile.id) },
                            onDuplicate = {
                                onDuplicateProfile(
                                    profile,
                                    copyName(context, profile.name, profiles),
                                )
                            },
                            onDelete = { pendingDelete = profile },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { profile ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_profile_title)) },
            text = { Text(stringResource(R.string.delete_profile_message, profile.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProfile(profile.id)
                        pendingDelete = null
                    },
                ) {
                    Text(stringResource(R.string.delete_profile))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

/** First free "Name (copy)" / "Name (copy 2)" variant for the given profile name. */
private fun copyName(context: Context, baseName: String, profiles: List<TimerProfile>): String {
    val existingNames = profiles.mapTo(HashSet()) { it.name }
    val firstCandidate = context.getString(R.string.copy_name, baseName)
    if (firstCandidate !in existingNames) return firstCandidate

    var index = 2
    while (true) {
        val candidate = context.getString(R.string.copy_name_numbered, baseName, index)
        if (candidate !in existingNames) return candidate
        index += 1
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileListPreview() {
    TimePhaserTheme(dynamicColor = false) {
        ProfileListContent(
            profiles = DefaultProfiles.all,
            onOpenSession = {},
            onEditProfile = {},
            onDuplicateProfile = { _, _ -> },
            onDeleteProfile = {},
            onAddProfile = {},
        )
    }
}
