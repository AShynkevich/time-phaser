package com.example.timerthrough

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.timerthrough.ui.session.SessionScreen
import com.example.timerthrough.ui.theme.TimerThroughTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun seededProfileShowsIdleSession() {
        composeRule.setContent {
            TimerThroughTheme(dynamicColor = false) {
                SessionScreen(
                    profileId = "assessment-session",
                    vmKey = "instrumented-session",
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Ready to start").assertIsDisplayed()
        composeRule.onNodeWithText("Start").assertIsDisplayed()
    }
}
