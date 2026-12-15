package com.ashynkevich.timephaser.ui.session

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.TimePhaserApplication
import com.ashynkevich.timephaser.data.DefaultProfiles
import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.ui.components.PhaseRow
import com.ashynkevich.timephaser.ui.theme.TimePhaserTheme

@Composable
fun SessionScreen(
    profileId: String,
    vmKey: String,
    onBack: () -> Unit,
) {
    val application = LocalContext.current.applicationContext as TimePhaserApplication
    val viewModel: SessionViewModel = viewModel(
        key = vmKey,
        factory = SessionViewModel.factory(
            profileId = profileId,
            repository = application.container.profileRepository,
            feedback = application.container.sessionFeedback,
        ),
    )
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onBack)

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
                    text = state.profile?.name.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onBack) {
                    Text(stringResource(R.string.back))
                }
            }

            Spacer(Modifier.height(8.dp))
            CurrentPhaseCard(state)
            Spacer(Modifier.height(12.dp))
            SessionControls(state = state, viewModel = viewModel)
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.phases),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))

            val phases = state.profile?.phases.orEmpty()
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(phases, key = { _, phase -> phase.id }) { index, phase ->
                    val status = state.statuses.getOrElse(index) { PhaseStatus.UPCOMING }
                    val remaining = if (index == state.currentPhaseIndex) {
                        state.currentPhaseRemainingSec
                    } else {
                        null
                    }
                    PhaseRow(
                        index = index,
                        phase = phase,
                        status = status,
                        remainingSec = remaining,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionScreenIdlePreview() {
    TimePhaserTheme(dynamicColor = false) {
        val profile = DefaultProfiles.assessmentSession
        Scaffold { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(12.dp))
                CurrentPhaseCard(
                    SessionUiState(
                        profile = profile,
                        statuses = List(profile.phases.size) { PhaseStatus.UPCOMING },
                        totalRemainingSec = profile.totalDurationSec.toLong(),
                    ),
                )
            }
        }
    }
}
