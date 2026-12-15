package com.ashynkevich.timephaser.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ashynkevich.timephaser.R
import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.ui.theme.PhaseAmberAccent
import com.ashynkevich.timephaser.ui.theme.PhaseAmberDark
import com.ashynkevich.timephaser.ui.theme.PhaseAmberLight
import com.ashynkevich.timephaser.ui.theme.PhaseGreenAccent
import com.ashynkevich.timephaser.ui.theme.PhaseGreenDark
import com.ashynkevich.timephaser.ui.theme.PhaseGreenLight
import com.ashynkevich.timephaser.ui.theme.PhaseGreyAccent
import com.ashynkevich.timephaser.ui.theme.PhaseGreyDark
import com.ashynkevich.timephaser.ui.theme.PhaseGreyLight
import com.ashynkevich.timephaser.ui.theme.TimePhaserTheme
import com.ashynkevich.timephaser.ui.util.formatClock
import com.ashynkevich.timephaser.ui.util.formatDurationLabel

private data class PhaseVisual(
    val container: Color,
    val content: Color,
    val accent: Color,
)

@Composable
private fun visualFor(status: PhaseStatus): PhaseVisual {
    val dark = isSystemInDarkTheme()
    return when (status) {
        PhaseStatus.RUNNING -> PhaseVisual(
            container = if (dark) PhaseGreenDark else PhaseGreenLight,
            content = if (dark) PhaseGreenLight else PhaseGreenDark,
            accent = PhaseGreenAccent,
        )

        PhaseStatus.WARNING -> PhaseVisual(
            container = if (dark) PhaseAmberDark else PhaseAmberLight,
            content = if (dark) PhaseAmberLight else PhaseAmberDark,
            accent = PhaseAmberAccent,
        )

        PhaseStatus.COMPLETED -> PhaseVisual(
            container = if (dark) PhaseGreyDark else PhaseGreyLight,
            content = MaterialTheme.colorScheme.onSurfaceVariant,
            accent = PhaseGreyAccent,
        )

        PhaseStatus.UPCOMING -> PhaseVisual(
            container = Color.Transparent,
            content = MaterialTheme.colorScheme.onSurface,
            accent = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
fun PhaseRow(
    index: Int,
    phase: Phase,
    status: PhaseStatus,
    remainingSec: Long? = null,
    modifier: Modifier = Modifier,
) {
    val visual = visualFor(status)
    val emphasized = status == PhaseStatus.RUNNING || status == PhaseStatus.WARNING

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = visual.container,
        contentColor = visual.content,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(visual.accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = phase.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
                )
                Text(
                    text = "${statusLabel(status)} · ${formatDurationLabel(phase.durationSec)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            if (remainingSec != null) {
                Text(
                    text = formatClock(remainingSec),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun statusLabel(status: PhaseStatus): String = when (status) {
    PhaseStatus.RUNNING -> stringResource(R.string.phase_running)
    PhaseStatus.WARNING -> stringResource(R.string.phase_ending_soon)
    PhaseStatus.COMPLETED -> stringResource(R.string.phase_done)
    PhaseStatus.UPCOMING -> stringResource(R.string.phase_upcoming)
}

@Preview(showBackground = true)
@Composable
private fun PhaseRowStatesPreview() {
    TimePhaserTheme(dynamicColor = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val phase = Phase(id = "p", name = "1st expert", durationSec = 30 * 60)
            PhaseRow(0, phase, PhaseStatus.COMPLETED)
            PhaseRow(1, phase, PhaseStatus.RUNNING, remainingSec = 24 * 60)
            PhaseRow(2, phase, PhaseStatus.WARNING, remainingSec = 45)
            PhaseRow(3, phase, PhaseStatus.UPCOMING)
        }
    }
}
