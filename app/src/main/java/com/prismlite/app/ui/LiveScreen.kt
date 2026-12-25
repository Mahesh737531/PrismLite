package com.prismlite.app.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.pedro.common.AudioCodec
import com.pedro.common.ConnectChecker
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.video.CameraHelper
import com.pedro.encoder.input.video.CameraOpenException
import com.pedro.library.rtmp.RtmpCamera2
import com.pedro.library.view.OpenGlView
import com.prismlite.app.model.FPS_OPTIONS
import com.prismlite.app.model.RESOLUTION_OPTIONS
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismPink
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant
import com.prismlite.app.ui.theme.PrismViolet

private fun resolutionSize(resolution: String): Pair<Int, Int> = when (resolution) {
    "720p" -> 1280 to 720
    "1440p" -> 2560 to 1440
    else -> 1920 to 1080
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isStreaming by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Idle") }
    var facing by remember { mutableStateOf(CameraHelper.Facing.BACK) }
    var showSheet by remember { mutableStateOf(false) }
    var hasPermissions by remember { mutableStateOf(false) }
    var preparedKey by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermissions = result[Manifest.permission.CAMERA] == true &&
            result[Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        )
    }

    val connectChecker = remember {
        object : ConnectChecker {
            override fun onConnectionStarted(url: String) {
                status = "Connecting…"
            }

            override fun onConnectionSuccess() {
                isStreaming = true
                status = "Live"
            }

            override fun onConnectionFailed(reason: String) {
                isStreaming = false
                status = "Failed: $reason"
            }

            override fun onDisconnect() {
                isStreaming = false
                status = "Disconnected"
            }

            override fun onAuthError() {
                isStreaming = false
                status = "Auth error"
            }

            override fun onAuthSuccess() {
                status = "Auth OK"
            }
        }
    }

    val openGlView = remember { OpenGlView(context) }
    val rtmpCamera = remember { RtmpCamera2(openGlView, connectChecker) }

    LaunchedEffect(Unit) {
        rtmpCamera.setVideoCodec(VideoCodec.H264)
        rtmpCamera.setAudioCodec(AudioCodec.AAC)
    }

    fun configKey(): String =
        "${settings.resolution}-${settings.fps}-${settings.bitrateKbps}-${facing.name}"

    fun prepareStream(): Boolean {
        if (!hasPermissions) return false
        val (w, h) = resolutionSize(settings.resolution)
        val rotation = CameraHelper.getCameraOrientation(context)
        if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview()
        val audioOk = rtmpCamera.prepareAudio(128 * 1024, 44100, true)
        val videoOk = rtmpCamera.prepareVideo(w, h, settings.fps, settings.bitrateKbps * 1000, 2, rotation)
        if (!audioOk || !videoOk) {
            status = "Prepare failed - try 720p / lower bitrate"
            preparedKey = null
            return false
        }
        rtmpCamera.startPreview(facing)
        preparedKey = configKey()
        return true
    }

    LaunchedEffect(hasPermissions) {
        if (hasPermissions) prepareStream()
    }

    DisposableEffect(Unit) {
        onDispose {
            if (rtmpCamera.isStreaming) rtmpCamera.stopStream()
            if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { openGlView }
        )

        if (!hasPermissions) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Camera and microphone permission required", color = Color.White, fontSize = 14.sp)
            }
        }

        if (settings.showOverlay && settings.overlayText.isNotBlank()) {
            Text(
                text = settings.overlayText,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, bottom = 200.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {
                if (!rtmpCamera.isStreaming) {
                    try {
                        rtmpCamera.switchCamera()
                        facing = if (facing == CameraHelper.Facing.BACK) CameraHelper.Facing.FRONT
                        else CameraHelper.Facing.BACK
                    } catch (e: CameraOpenException) {
                        status = "Camera switch failed"
                    }
                }
            }) {
                Icon(Icons.Outlined.Cameraswitch, contentDescription = "Switch camera", tint = Color.White)
            }
            IconButton(onClick = { showSheet = true }) {
                Icon(Icons.Outlined.Settings, contentDescription = "Stream settings", tint = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeChip("Camera", selected = true, onClick = { })
                ModeChip("Screen", selected = false, onClick = { })
                ModeChip("VTuber", selected = false, onClick = { })
            }
            Spacer(Modifier.height(12.dp))

            Text(text = status, color = PrismMuted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(PrismPink, PrismViolet)))
                    .clickable {
                        if (rtmpCamera.isStreaming) {
                            rtmpCamera.stopStream()
                            isStreaming = false
                            preparedKey = null
                            status = "Stopped"
                        } else if (settings.streamKey.isBlank()) {
                            status = "Stream key required"
                        } else if (!settings.rtmpUrl.startsWith("rtmp")) {
                            status = "RTMP URL must start with rtmp:// or rtmps://"
                        } else if (hasPermissions) {
                            if (preparedKey != configKey() && !prepareStream()) return@clickable
                            val url = settings.rtmpUrl.trimEnd('/') + "/" + settings.streamKey.trimStart('/')
                            rtmpCamera.startStream(url)
                            status = "Connecting…"
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isStreaming) "STOP" else "LIVE",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${settings.resolution} · ${settings.fps} fps · ${settings.bitrateKbps} kbps",
                color = PrismMuted,
                fontSize = 12.sp
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = PrismSurface
        ) {
            StreamSettingsSheet(
                settings = settings,
                onSettingsChange = onSettingsChange
            )
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = if (selected) Color.White else PrismMuted,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) PrismSurfaceVariant else Color.Transparent)
            .border(1.dp, PrismSurfaceVariant, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun StreamSettingsSheet(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Stream settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = settings.rtmpUrl,
            onValueChange = { onSettingsChange(settings.copy(rtmpUrl = it)) },
            label = { Text("RTMP URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = settings.streamKey,
            onValueChange = { onSettingsChange(settings.copy(streamKey = it)) },
            label = { Text("Stream key") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = settings.overlayText,
            onValueChange = { onSettingsChange(settings.copy(overlayText = it)) },
            label = { Text("Overlay text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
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
        Spacer(Modifier.height(10.dp))

        Text("FPS", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FPS_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.fps == option,
                    onClick = { onSettingsChange(settings.copy(fps = option)) },
                    label = { Text(option.toString()) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Text("Bitrate: ${settings.bitrateKbps} kbps", color = PrismMuted, fontSize = 12.sp)
        Slider(
            value = settings.bitrateKbps.toFloat(),
            onValueChange = { onSettingsChange(settings.copy(bitrateKbps = it.toInt())) },
            valueRange = 500f..12000f
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Resolution/FPS/bitrate changes apply the next time you go live.",
            color = PrismMuted,
            fontSize = 11.sp
        )
    }
}
