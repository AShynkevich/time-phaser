package com.ashynkevich.timephaser.ui.profiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.ui.util.formatDurationLabel

@Composable
internal fun ProfileCard(
    profile: TimerProfile,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = profile.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            val actualLabel = formatDurationLabel(profile.totalDurationSec)
            val totalLabel = if (profile.sessionDurationSec != profile.totalDurationSec) {
                stringResource(
                    R.string.total_summary_with_planned,
                    actualLabel,
                    formatDurationLabel(profile.sessionDurationSec),
                )
            } else {
                stringResource(R.string.total_summary, actualLabel)
            }
            Text(
                text = stringResource(R.string.phases_count, profile.phases.size) + " · " + totalLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onEdit) {
                    Text(stringResource(R.string.edit_profile))
                }
                TextButton(onClick = onDuplicate) {
                    Text(stringResource(R.string.duplicate_profile))
                }
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.delete_profile))
                }
            }
        }
    }
}
