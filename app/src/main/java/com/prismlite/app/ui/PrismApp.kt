package com.prismlite.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.prismlite.app.model.ProfileStore
import com.prismlite.app.model.SettingsStore
import com.prismlite.app.model.StreamHistory
import com.prismlite.app.model.StreamSettings

enum class Screen { HOME, LIVE, VIDEO, PHOTO, CONNECT, STUDIO, SETTINGS }

@Composable
fun PrismApp(initialScreen: String? = null) {
    var screen by rememberSaveable {
        mutableStateOf(
            when (initialScreen) {
                "LIVE" -> Screen.LIVE
                "STUDIO" -> Screen.STUDIO
                else -> Screen.HOME
            }
        )
    }
    val context = LocalContext.current
    var settings by remember { mutableStateOf(SettingsStore.load(context)) }

    val updateSettings: (StreamSettings) -> Unit = { newSettings ->
        settings = newSettings
        SettingsStore.save(context, newSettings)
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        when (screen) {
            Screen.HOME -> HomeScreen(
                settings = settings,
                onSettingsChange = updateSettings,
                onOpen = { screen = it },
                onProfile = { profile ->
                    updateSettings(settings.copy(rtmpUrl = profile.url, streamKey = profile.key))
                    screen = Screen.LIVE
                },
                onGoLive = {
                    updateSettings(settings.copy(saveLiveVideo = settings.autoRecord))
                    screen = Screen.LIVE
                }
            )
            Screen.LIVE -> LiveScreen(
                settings = settings,
                onSettingsChange = updateSettings,
                onBack = { screen = Screen.HOME }
            )
            Screen.VIDEO, Screen.PHOTO, Screen.CONNECT -> ModeScreen(
                mode = screen,
                onBack = { screen = Screen.HOME }
            )
            Screen.STUDIO -> StudioScreen(
                settings = settings,
                onSettingsChange = updateSettings,
                onBack = { screen = Screen.HOME }
            )
            Screen.SETTINGS -> SettingsScreen(
                settings = settings,
                onBack = { screen = Screen.HOME },
                onReset = {
                    updateSettings(StreamSettings())
                    StreamHistory.clear(context)
                    ProfileStore.save(context, emptyList())
                }
            )
        }
    }
}
