package com.ashynkevich.timephaser.ui.session

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val application = context.applicationContext as TimePhaserApplication
    val viewModel: SessionViewModel = viewModel(
        key = "session-$profileId",
        factory = SessionViewModel.factory(
            profileId = profileId,
            repository = application.container.profileRepository,
            feedback = application.container.sessionFeedback,
            alarms = application.container.sessionAlarmScheduler,
            sessionStore = application.container.activeSessionStore,
        ),
    )
    val state by viewModel.uiState.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }
    val startSession: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.start()
    }

    val view = LocalView.current
    val keepScreenOn = state.lifecycle == SessionLifecycle.RUNNING
    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }
    val requestBack: () -> Unit = {
        if (state.isActive) showLeaveDialog = true else onBack()
    }
    BackHandler(onBack = requestBack)

    if (showLeaveDialog) {
        LeaveSessionDialog(
            running = state.lifecycle == SessionLifecycle.RUNNING,
            onLeave = {
                showLeaveDialog = false
                onBack()
            },
            onStay = { showLeaveDialog = false },
        )
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            val isShortHeight = maxHeight < SHORT_HEIGHT_THRESHOLD

            Column(modifier = Modifier.fillMaxSize()) {
                SessionHeader(title = state.profile?.name.orEmpty(), onBack = requestBack)
                Spacer(Modifier.height(8.dp))

                if (isShortHeight) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            CurrentPhaseCard(state)
                            Spacer(Modifier.height(12.dp))
                            SessionControls(
                                state = state,
                                onStart = startSession,
                                onPause = viewModel::pause,
                                onResume = viewModel::resume,
                                onSkip = viewModel::skipNext,
                                onReset = viewModel::reset,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(0.55f)
                                .fillMaxHeight(),
                        ) {
                            PhasesTitle()
                            Spacer(Modifier.height(8.dp))
                            PhaseList(state = state, modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    CurrentPhaseCard(state)
                    Spacer(Modifier.height(12.dp))
                    SessionControls(
                        state = state,
                        onStart = startSession,
                        onPause = viewModel::pause,
                        onResume = viewModel::resume,
                        onSkip = viewModel::skipNext,
                        onReset = viewModel::reset,
                    )
                    Spacer(Modifier.height(16.dp))
                    PhasesTitle()
                    Spacer(Modifier.height(8.dp))
                    PhaseList(state = state, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PhasesTitle() {
    Text(
        text = stringResource(R.string.phases),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun PhaseList(state: SessionUiState, modifier: Modifier = Modifier) {
    val phases = state.profile?.phases.orEmpty()
    LazyColumn(
        modifier = modifier,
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

private val SHORT_HEIGHT_THRESHOLD = 480.dp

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
