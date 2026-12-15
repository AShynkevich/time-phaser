package com.ashynkevich.timephaser.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.ashynkevich.timephaser.ui.editor.ProfileEditorScreen
import com.ashynkevich.timephaser.ui.profiles.ProfileListScreen
import com.ashynkevich.timephaser.ui.session.SessionScreen
import java.util.UUID

private const val ROUTE_PROFILES = "profiles"

/**
 * Tiny hand-rolled router. Routes are `saveable` strings so the screen survives
 * rotation without pulling in a navigation dependency for three screens.
 */
@Composable
fun TimePhaserRoot() {
    var route by rememberSaveable { mutableStateOf(ROUTE_PROFILES) }

    val segments = route.split("/")
    val kind = segments.getOrNull(0)
    val id = segments.getOrNull(1)
    val token = segments.getOrNull(2)

    when {
        kind == "session" && id != null && token != null -> {
            SessionScreen(
                profileId = id,
                vmKey = token,
                onBack = { route = ROUTE_PROFILES },
            )
        }

        kind == "edit" && id != null && token != null -> {
            ProfileEditorScreen(
                profileId = id.takeUnless { it == "new" },
                vmKey = token,
                onDone = { route = ROUTE_PROFILES },
            )
        }

        else -> {
            ProfileListScreen(
                onOpenSession = { profileId -> route = "session/$profileId/${UUID.randomUUID()}" },
                onEditProfile = { profileId -> route = "edit/$profileId/${UUID.randomUUID()}" },
                onAddProfile = { route = "edit/new/${UUID.randomUUID()}" },
            )
        }
    }
}
