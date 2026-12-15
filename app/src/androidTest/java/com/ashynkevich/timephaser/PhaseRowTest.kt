package com.ashynkevich.timephaser

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ashynkevich.timephaser.domain.model.Phase
import com.ashynkevich.timephaser.domain.model.PhaseStatus
import com.ashynkevich.timephaser.ui.components.PhaseRow
import com.ashynkevich.timephaser.ui.theme.TimePhaserTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhaseRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val phase = Phase(id = "p", name = "1st expert", durationSec = 30 * 60)

    private fun show(status: PhaseStatus, remainingSec: Long? = null) {
        composeRule.setContent {
            TimePhaserTheme(dynamicColor = false) {
                PhaseRow(
                    index = 0,
                    phase = phase,
                    status = status,
                    remainingSec = remainingSec,
                )
            }
        }
    }

    @Test
    fun runningPhaseShowsRunningLabelAndRemaining() {
        show(PhaseStatus.RUNNING, remainingSec = 20 * 60)
        composeRule.onNodeWithText("Running", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("20:00").assertIsDisplayed()
    }

    @Test
    fun warningPhaseShowsEndingSoonLabel() {
        show(PhaseStatus.WARNING, remainingSec = 45)
        composeRule.onNodeWithText("Ending soon", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("00:45").assertIsDisplayed()
    }

    @Test
    fun completedPhaseShowsDoneLabel() {
        show(PhaseStatus.COMPLETED)
        composeRule.onNodeWithText("Done", substring = true).assertIsDisplayed()
    }

    @Test
    fun upcomingPhaseShowsUpcomingLabel() {
        show(PhaseStatus.UPCOMING)
        composeRule.onNodeWithText("Upcoming", substring = true).assertIsDisplayed()
    }
}
