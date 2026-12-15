package com.ashynkevich.timephaser.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.ui.util.formatDurationLabel
import com.ashynkevich.timephaser.ui.util.parseMinutesToSeconds

@Composable
internal fun SessionTimeSummary(state: EditorUiState) {
    val actualSec = state.actualDurationSec
    val plannedSec = parseMinutesToSeconds(state.sessionTimeText)
    val isOver = plannedSec != null && actualSec > plannedSec
    val sessionTimeInvalid = state.sessionTimeText.isNotBlank() && plannedSec == null

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(R.string.actual_session_time, formatDurationLabel(actualSec)),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )

        // Always occupy the same line height so typing never shifts the form.
        val statusText: String
        val statusIsError: Boolean
        when {
            sessionTimeInvalid -> {
                statusText = stringResource(R.string.error_session_time_inline)
                statusIsError = true
            }
            plannedSec == null -> {
                statusText = ""
                statusIsError = false
            }
            else -> {
                val delta = plannedSec - actualSec
                when {
                    delta > 0 -> {
                        statusText = stringResource(R.string.session_time_left, formatDurationLabel(delta))
                        statusIsError = false
                    }
                    delta == 0 -> {
                        statusText = stringResource(R.string.session_time_exact)
                        statusIsError = false
                    }
                    else -> {
                        statusText = stringResource(R.string.session_time_over, formatDurationLabel(-delta))
                        statusIsError = true
                    }
                }
            }
        }
        Box(modifier = Modifier.height(18.dp), contentAlignment = Alignment.CenterStart) {
            if (statusText.isNotEmpty()) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statusIsError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
        }
    }
}
