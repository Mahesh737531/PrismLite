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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismlite.app.model.ASPECT_OPTIONS
import com.prismlite.app.model.FPS_OPTIONS
import com.prismlite.app.model.KEYFRAME_OPTIONS
import com.prismlite.app.model.RESOLUTION_OPTIONS
import com.prismlite.app.model.ProfileStore
import com.prismlite.app.model.StreamProfile
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.model.VIDEO_QUALITY_OPTIONS
import com.prismlite.app.ui.theme.PrismAccent
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismSheet
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant

private val PLATFORMS = listOf(
    "YouTube" to "rtmps://a.rtmp.youtube.com/live2",
    "Twitch" to "rtmp://live.twitch.tv/app",
    "KICK" to "rtmps://fa723fc1b171.global-contribute.live-video.net:443/app",
    "Facebook" to "rtmps://live-api-s.facebook.com:443/rtmp/",
    "Instagram" to "rtmps://live-upload.instagram.com:443/rtmp/",
    "SOOP" to "rtmp://live.sooplive.co.kr/app",
    "BAND" to "rtmp://live.band.us/live",
    "CHZZK" to "rtmps://live.chzzk.com:443/app",
    "NAVER Shopping" to "rtmp://live.shopping.naver.com/app",
    "Custom RTMP" to ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoLiveSheet(
    settings: StreamSettings,
    profiles: List<StreamProfile>,
    onDismiss: () -> Unit,
    onQuality: () -> Unit,
    onChannels: () -> Unit,
    onGoLive: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PrismSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Go live",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(Modifier.height(14.dp))

            // channel card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PrismSurface)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrismAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (profiles.firstOrNull()?.name ?: settings.streamName)
                            .take(2)
                            .uppercase(),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profiles.firstOrNull()?.name ?: settings.streamName,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "RTMP · ${settings.rtmpUrl.take(48)}",
                        color = PrismMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${settings.resolution} ▾",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PrismSurface)
                        .clickable { onQuality() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "My channels",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PrismSurface)
                        .clickable { onChannels() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(PrismAccent)
                    .clickable { onGoLive() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Go Live",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(PrismSurface)
                    .clickable { onDismiss() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Cancel", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamQualitySheet(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PrismSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Stream Quality",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Close",
                    color = PrismAccent,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }
            Spacer(Modifier.height(16.dp))

            Text("Resolution", color = PrismMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RESOLUTION_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = settings.resolution == option,
                        onClick = { onSettingsChange(settings.copy(resolution = option)) },
                        label = { Text(option) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Video quality", color = PrismMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VIDEO_QUALITY_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = settings.videoQuality == option,
                        onClick = { onSettingsChange(settings.copy(videoQuality = option)) },
                        label = { Text(option) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Bitrate · Max ${settings.bitrateKbps} kbps", color = PrismMuted, fontSize = 12.sp)
            Slider(
                value = settings.bitrateKbps.toFloat(),
                onValueChange = {
                    val stepped = (it / 500f).toInt() * 500
                    onSettingsChange(settings.copy(bitrateKbps = stepped.coerceIn(1000, 9500)))
                },
                valueRange = 1000f..9500f,
                steps = 16
            )
            Spacer(Modifier.height(6.dp))

            Text("Frame rate", color = PrismMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FPS_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = settings.fps == option,
                        onClick = { onSettingsChange(settings.copy(fps = option)) },
                        label = { Text("$option fps") }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Keyframe interval", color = PrismMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KEYFRAME_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = settings.keyframeSec == option,
                        onClick = { onSettingsChange(settings.copy(keyframeSec = option)) },
                        label = { Text("${option} s") }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Aspect ratio", color = PrismMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ASPECT_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = settings.aspectRatio == option,
                        onClick = { onSettingsChange(settings.copy(aspectRatio = option)) },
                        label = { Text(option) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Resolution / fps / keyframe apply the next time you go live. Bitrate can change while live.",
                color = PrismMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun MyChannelsScreen(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    onDismiss: () -> Unit,
    onAddChannel: () -> Unit
) {
    val context = LocalContext.current
    var channels by remember { mutableStateOf(ProfileStore.list(context)) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrismSheet)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PrismAccent)
                    .clickable { onAddChannel() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "My channels",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Close",
                color = PrismAccent,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onDismiss() }
            )
        }
        Spacer(Modifier.height(14.dp))

        Text(
            text = if (settings.multiEnabled) "Multistream ON" else "Multistream OFF",
            color = if (settings.multiEnabled) Color.Black else Color.White,
            fontSize = 12.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (settings.multiEnabled) PrismAccent else PrismSurface)
                .clickable { onSettingsChange(settings.copy(multiEnabled = !settings.multiEnabled)) }
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(14.dp))

        Text("RTMP", color = PrismMuted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))

        if (channels.isEmpty()) {
            Text(
                "No channels yet — tap + to add a platform or custom RTMP.",
                color = PrismMuted,
                fontSize = 12.sp
            )
        } else {
            channels.forEach { channel ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrismSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(channel.name, color = Color.White, fontSize = 14.sp)
                        Text(channel.url, color = PrismMuted, fontSize = 11.sp)
                    }
                    Text(
                        text = "Disconnect",
                        color = PrismAccent,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            ProfileStore.remove(context, channel)
                            channels = ProfileStore.list(context)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatformPickerSheet(
    onPick: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = PrismSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Welcome!",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "Broadcast on the platform you want.",
                color = PrismMuted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))

            PLATFORMS.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (name, url) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PrismSurface)
                                .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(14.dp))
                                .clickable { onPick(name, url) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
