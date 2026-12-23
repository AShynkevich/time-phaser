package com.ashynkevich.timephaser.ui.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.ui.util.formatClock

@Composable
internal fun CurrentPhaseCard(state: SessionUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val headline = when (state.lifecycle) {
                SessionLifecycle.IDLE -> stringResource(R.string.ready_to_start)
                SessionLifecycle.FINISHED -> stringResource(R.string.session_complete)
                else -> state.currentPhaseName.orEmpty()
            }
            Text(
                text = headline,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))

            val bigTime = when (state.lifecycle) {
                SessionLifecycle.IDLE -> state.profile?.totalDurationSec?.toLong() ?: 0L
                else -> state.currentPhaseRemainingSec
            }
            Text(
                text = formatClock(bigTime),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )

            if (state.isActive && state.currentPhaseDurationSec > 0L) {
                Spacer(Modifier.height(12.dp))
                val fraction = (
                    1f - state.currentPhaseRemainingSec.toFloat() / state.currentPhaseDurationSec
                    ).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.total_remaining,
                    formatClock(state.totalRemainingSec),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun SessionHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.back))
        }
    }
}

@Composable
internal fun LeaveSessionDialog(
    running: Boolean,
    onLeave: () -> Unit,
    onStay: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onStay,
        title = {
            Text(
                stringResource(
                    if (running) {
                        R.string.leave_session_running_title
                    } else {
                        R.string.leave_session_paused_title
                    },
                ),
            )
        },
        text = {
            Text(
                stringResource(
                    if (running) {
                        R.string.leave_session_running_text
                    } else {
                        R.string.leave_session_paused_text
                    },
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = onLeave) {
                Text(stringResource(R.string.leave_session_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onStay) {
                Text(stringResource(R.string.leave_session_stay))
            }
        },
    )
}

@Composable
internal fun SessionControls(
    state: SessionUiState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: () -> Unit,
    onReset: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        when (state.lifecycle) {
            SessionLifecycle.IDLE -> {
                Button(onClick = onStart) {
                    Text(stringResource(R.string.start))
                }
            }

            SessionLifecycle.RUNNING -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onPause) {
                        Text(stringResource(R.string.pause))
                    }
                    OutlinedButton(onClick = onSkip) {
                        Text(stringResource(R.string.skip))
                    }
                    TextButton(onClick = onReset) {
                        Text(stringResource(R.string.reset))
                    }
                }
            }

            SessionLifecycle.PAUSED -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onResume) {
                        Text(stringResource(R.string.resume))
                    }
                    OutlinedButton(onClick = onSkip) {
                        Text(stringResource(R.string.skip))
                    }
                    TextButton(onClick = onReset) {
                        Text(stringResource(R.string.reset))
                    }
                }
            }

            SessionLifecycle.FINISHED -> {
                Button(onClick = onReset) {
                    Text(stringResource(R.string.reset))
                }
            }
        }
    }
}
