package com.prismlite.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismlite.app.model.MODE_OPTIONS
import com.prismlite.app.model.ProfileStore
import com.prismlite.app.model.StreamHistory
import com.prismlite.app.model.StreamProfile
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.ui.theme.PrismAccent
import com.prismlite.app.ui.theme.PrismBg
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismSheet
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant

@Composable
fun HomeScreen(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    onOpen: (Screen) -> Unit,
    onProfile: (StreamProfile) -> Unit = {},
    onGoLive: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val profiles = remember { ProfileStore.list(context) }
    val lastStream = remember { StreamHistory.list(context).firstOrNull() }

    var showGoLive by remember { mutableStateOf(false) }
    var showQuality by remember { mutableStateOf(false) }
    var showChannels by remember { mutableStateOf(false) }
    var showPlatforms by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "PRISM LITE",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { onOpen(Screen.SETTINGS) }) {
                Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color.White)
            }
        }

        Spacer(Modifier.height(18.dp))

        // Mode chip: Screen | Camera | VTuber (selected = white fill, black text)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(PrismSurface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            MODE_OPTIONS.forEach { mode ->
                val selected = settings.mode == mode
                Text(
                    text = mode.replaceFirstChar { it.uppercase() },
                    color = if (selected) Color.Black else PrismMuted,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Color.White else Color.Transparent)
                        .clickable { onSettingsChange(settings.copy(mode = mode)) }
                        .padding(vertical = 10.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Preview card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0D182A))
                .border(1.5.dp, PrismSurfaceVariant, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when (settings.mode) {
                    "screen" -> settings.aspectRatio
                    "vtuber" -> "VTuber avatar"
                    else -> "Camera preview"
                },
                color = PrismMuted,
                fontSize = 15.sp
            )
            Text(
                text = "${settings.resolution} · ${settings.fps} fps · ${settings.bitrateKbps} kbps",
                color = PrismMuted,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Video aspect ratio: ${settings.aspectRatio} / Capture orientation: " +
                if (settings.aspectRatio == "16:9") "Landscape" else "Portrait",
            color = PrismMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(18.dp))

        // Ready button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(PrismAccent)
                .clickable { showGoLive = true }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ready",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }

        if (lastStream != null) {
            Spacer(Modifier.height(10.dp))
            Text(text = "Last stream: $lastStream", color = PrismMuted, fontSize = 11.sp)
        }

        Spacer(Modifier.weight(1f))

        // Bottom navigation: CONNECT · LIVE · VIDEO · PHOTO (text tabs, lime dot on active)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab("CONNECT", active = false) { onOpen(Screen.CONNECT) }
            BottomTab("LIVE", active = true) { }
            BottomTab("VIDEO", active = false) { onOpen(Screen.VIDEO) }
            BottomTab("PHOTO", active = false) { onOpen(Screen.PHOTO) }
        }
    }

    if (showGoLive) {
        GoLiveSheet(
            settings = settings,
            profiles = profiles,
            onDismiss = { showGoLive = false },
            onQuality = { showQuality = true },
            onChannels = { showChannels = true },
            onGoLive = {
                showGoLive = false
                onGoLive()
            }
        )
    }

    if (showQuality) {
        StreamQualitySheet(
            settings = settings,
            onSettingsChange = onSettingsChange,
            onDismiss = { showQuality = false }
        )
    }

    if (showChannels) {
        MyChannelsScreen(
            settings = settings,
            onSettingsChange = onSettingsChange,
            onDismiss = { showChannels = false },
            onAddChannel = {
                showChannels = false
                showPlatforms = true
            }
        )
    }

    if (showPlatforms) {
        PlatformPickerSheet(
            onPick = { name, url ->
                onSettingsChange(settings.copy(rtmpUrl = url, streamName = name))
                showPlatforms = false
            },
            onDismiss = { showPlatforms = false }
        )
    }
}

@Composable
private fun BottomTab(label: String, active: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = if (active) Color.White else PrismMuted,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.clickable(onClick = onClick)
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) PrismAccent else Color.Transparent)
        )
    }
}
