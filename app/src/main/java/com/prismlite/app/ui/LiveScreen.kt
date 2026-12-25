package com.prismlite.app.ui

import android.Manifest
import android.graphics.Bitmap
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
import androidx.compose.material.icons.outlined.FiberManualRecord
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.pedro.common.AudioCodec
import com.pedro.common.ConnectChecker
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.video.CameraHelper
import com.pedro.encoder.input.video.CameraOpenException
import com.pedro.encoder.input.gl.render.filters.BeautyFilterRender
import com.pedro.encoder.input.gl.render.filters.GreyScaleFilterRender
import com.pedro.encoder.input.gl.render.filters.NegativeFilterRender
import com.pedro.library.base.recording.RecordController
import com.pedro.library.rtmp.RtmpCamera2
import com.pedro.library.view.OpenGlView
import com.prismlite.app.model.AUTO_STOP_OPTIONS
import com.prismlite.app.model.CODEC_OPTIONS
import com.prismlite.app.model.FILTER_OPTIONS
import com.prismlite.app.model.FPS_OPTIONS
import com.prismlite.app.model.RESOLUTION_OPTIONS
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismPink
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant
import com.prismlite.app.ui.theme.PrismViolet
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.delay

private fun resolutionSize(resolution: String): Pair<Int, Int> = when (resolution) {
    "720p" -> 1280 to 720
    "1440p" -> 2560 to 1440
    else -> 1920 to 1080
}

private fun formatElapsed(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    var isStreaming by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Idle") }
    var facing by remember { mutableStateOf(CameraHelper.Facing.BACK) }
    var showSheet by remember { mutableStateOf(false) }
    var hasPermissions by remember { mutableStateOf(false) }
    var preparedKey by remember { mutableStateOf<String?>(null) }
    var lanternOn by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf(0) }
    var countdown by remember { mutableStateOf(0) }
    var retries by remember { mutableStateOf(0) }
    var reconnectTick by remember { mutableStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var bytesSent by remember { mutableStateOf(0L) }
    var droppedFrames by remember { mutableStateOf(0L) }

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
                retries = 0
                status = "Live"
            }

            override fun onConnectionFailed(reason: String) {
                isStreaming = false
                status = "Failed: $reason"
                val badUrl = reason.contains("malformed", ignoreCase = true)
                if (!badUrl && settings.autoReconnect && retries < 3) {
                    retries += 1
                    reconnectTick += 1
                }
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
        rtmpCamera.setAudioCodec(AudioCodec.AAC)
    }

    fun applyFilter(name: String) {
        val gl = rtmpCamera.getGlInterface()
        when (name) {
            "beauty" -> gl.setFilter(BeautyFilterRender())
            "grey" -> gl.setFilter(GreyScaleFilterRender())
            "negative" -> gl.setFilter(NegativeFilterRender())
            else -> gl.clearFilters()
        }
    }

    fun takeScreenshot() {
        try {
            rtmpCamera.getGlInterface().takePhoto { bitmap ->
                if (bitmap != null) {
                    val dir = File(context.getExternalFilesDir(null), "photos").apply { mkdirs() }
                    val file = File(dir, "PRISM_${System.currentTimeMillis()}.png")
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    status = "Photo saved"
                }
            }
        } catch (e: Exception) {
            status = "Screenshot failed: ${e.message}"
        }
    }

    fun configKey(): String =
        "${settings.resolution}-${settings.fps}-${settings.bitrateKbps}-${settings.codec}-${settings.echoCanceler}-${settings.noiseSuppressor}-${facing.name}"

    fun prepareStream(): Boolean {
        if (!hasPermissions) return false
        val (w, h) = resolutionSize(settings.resolution)
        val rotation = CameraHelper.getCameraOrientation(context)
        if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview()
        rtmpCamera.setVideoCodec(if (settings.codec == "H265") VideoCodec.H265 else VideoCodec.H264)
        val audioOk = rtmpCamera.prepareAudio(
            128 * 1024, 44100, true, settings.echoCanceler, settings.noiseSuppressor
        )
        val videoOk = rtmpCamera.prepareVideo(w, h, settings.fps, settings.bitrateKbps * 1000, 2, rotation)
        if (!audioOk || !videoOk) {
            status = "Prepare failed - try 720p / lower bitrate"
            preparedKey = null
            return false
        }
        rtmpCamera.startPreview(facing)
        rtmpCamera.setZoom(settings.zoom)
        runCatching { applyFilter(settings.filter) }
        preparedKey = configKey()
        return true
    }

    fun buildStreamUrl(): String? {
        val base = settings.rtmpUrl.trim().replace(Regex("\\s+"), "")
        val key = settings.streamKey.trim().replace(Regex("\\s+"), "")
        if (base.isEmpty()) return null
        val lower = base.lowercase()
        val normalized = when {
            lower.startsWith("rtmps://") -> "rtmps://" + base.substring(8)
            lower.startsWith("rtmp://") -> "rtmp://" + base.substring(7)
            else -> return null
        }
        return when {
            key.isEmpty() -> normalized.trimEnd('/')
            normalized.trimEnd('/').endsWith("/$key") -> normalized
            else -> normalized.trimEnd('/') + "/" + key
        }
    }

    fun startStreamNow() {
        if (rtmpCamera.isStreaming) return
        if (!hasPermissions) return
        val url = buildStreamUrl()
        if (url == null) {
            status = "RTMP URL must start with rtmp:// or rtmps://"
            return
        }
        val uri = android.net.Uri.parse(url)
        if (uri.host.isNullOrEmpty() || uri.pathSegments.size < 2) {
            status = "Bad URL: $url"
            return
        }
        if (preparedKey != configKey() && !prepareStream()) return
        try {
            rtmpCamera.startStream(url)
            status = "Connecting…"
        } catch (e: Exception) {
            status = "Start failed: ${e.message}"
        }
    }

    LaunchedEffect(hasPermissions) {
        if (hasPermissions) prepareStream()
    }

    LaunchedEffect(isStreaming, isRecording) {
        view.keepScreenOn = isStreaming || isRecording
    }

    LaunchedEffect(isStreaming) {
        if (isStreaming) {
            elapsed = 0
            while (true) {
                delay(1000)
                elapsed += 1
            }
        } else {
            elapsed = 0
        }
    }

    LaunchedEffect(settings.filter) {
        runCatching { applyFilter(settings.filter) }
    }

    LaunchedEffect(settings.mirror) {
        runCatching {
            val gl = rtmpCamera.getGlInterface()
            gl.setIsStreamHorizontalFlip(settings.mirror)
            gl.setIsPreviewHorizontalFlip(settings.mirror)
        }
    }

    LaunchedEffect(settings.muteVideo) {
        runCatching {
            val gl = rtmpCamera.getGlInterface()
            if (settings.muteVideo) gl.muteVideo() else gl.unMuteVideo()
        }
    }

    LaunchedEffect(isStreaming) {
        if (isStreaming) {
            while (true) {
                delay(1000)
                runCatching {
                    val client = rtmpCamera.getStreamClient()
                    bytesSent = client.getBytesSend()
                    droppedFrames = client.getDroppedVideoFrames()
                }
            }
        } else {
            bytesSent = 0L
            droppedFrames = 0L
        }
    }

    LaunchedEffect(elapsed) {
        if (settings.autoStopMinutes > 0 && isStreaming && elapsed >= settings.autoStopMinutes * 60) {
            runCatching { rtmpCamera.stopStream() }
            isStreaming = false
            status = "Auto-stopped after ${settings.autoStopMinutes} min"
        }
    }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
            if (countdown == 0) startStreamNow()
        }
    }

    LaunchedEffect(reconnectTick) {
        if (reconnectTick == 0) return@LaunchedEffect
        delay(3000)
        val url = buildStreamUrl() ?: return@LaunchedEffect
        try {
            if (rtmpCamera.isStreaming) rtmpCamera.stopStream()
            status = "Reconnecting (${retries}/3)…"
            rtmpCamera.startStream(url)
        } catch (e: Exception) {
            status = "Reconnect failed: ${e.message}"
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            view.keepScreenOn = false
            runCatching { if (rtmpCamera.isRecording) rtmpCamera.stopRecord() }
            runCatching { if (rtmpCamera.isStreaming) rtmpCamera.stopStream() }
            runCatching { if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview() }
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
                if (lanternOn) {
                    rtmpCamera.disableLantern()
                    lanternOn = false
                } else {
                    try {
                        rtmpCamera.enableLantern()
                        lanternOn = true
                    } catch (e: Exception) {
                        status = "Torch not available"
                    }
                }
            }) {
                Icon(
                    if (lanternOn) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                    contentDescription = "Torch",
                    tint = if (lanternOn) PrismPink else Color.White
                )
            }
            IconButton(onClick = { takeScreenshot() }) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = "Screenshot", tint = Color.White)
            }
            if (isRecording) {
                IconButton(onClick = {
                    if (isPaused) {
                        runCatching { rtmpCamera.resumeRecord() }
                        isPaused = false
                        status = "Recording…"
                    } else {
                        runCatching { rtmpCamera.pauseRecord() }
                        isPaused = true
                        status = "Recording paused"
                    }
                }) {
                    Icon(
                        if (isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                        contentDescription = "Pause recording",
                        tint = Color.White
                    )
                }
            }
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

            Text(
                text = if (isStreaming) "● $status  ${formatElapsed(elapsed)}" else status,
                color = if (isStreaming) PrismPink else PrismMuted,
                fontSize = 12.sp
            )
            if (isStreaming) {
                Text(
                    text = "sent ${"%.2f".format(bytesSent / 1024.0 / 1024.0)} MB · dropped $droppedFrames frames",
                    color = PrismMuted,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                IconButton(onClick = {
                    if (rtmpCamera.isRecording) {
                        rtmpCamera.stopRecord()
                        isRecording = false
                        status = "Recording stopped"
                    } else {
                        val dir = File(context.getExternalFilesDir(null), "recordings").apply { mkdirs() }
                        val file = File(dir, "PRISM_${System.currentTimeMillis()}.mp4")
                        try {
                            rtmpCamera.startRecord(file.absolutePath) { recordStatus ->
                                isRecording = recordStatus == RecordController.Status.RECORDING
                            }
                            isRecording = true
                            status = "Recording…"
                        } catch (e: Exception) {
                            status = "Record failed: ${e.message}"
                        }
                    }
                }) {
                    Icon(
                        Icons.Outlined.FiberManualRecord,
                        contentDescription = "Record",
                        tint = if (isRecording) PrismPink else Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PrismPink, PrismViolet)))
                        .clickable {
                            if (rtmpCamera.isStreaming) {
                                runCatching { rtmpCamera.stopStream() }
                                    .onFailure { status = "Stop error: ${it.message}" }
                                isStreaming = false
                                countdown = 0
                                preparedKey = null
                                status = "Stopped"
                            } else if (countdown > 0) {
                                countdown = 0
                                status = "Cancelled"
                            } else if (settings.countdown) {
                                status = "Starting in 3…"
                                countdown = 3
                            } else {
                                startStreamNow()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            isStreaming -> "STOP"
                            countdown > 0 -> "$countdown"
                            else -> "LIVE"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                }

                IconButton(onClick = {
                    val newZoom = if (settings.zoom >= 1f) 0f else (settings.zoom + 0.25f).coerceAtMost(1f)
                    onSettingsChange(settings.copy(zoom = newZoom))
                    rtmpCamera.setZoom(newZoom)
                }) {
                    Text("${(settings.zoom * 4).toInt()}x", color = Color.White, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "${settings.resolution} · ${settings.fps} fps · ${settings.bitrateKbps} kbps · ${settings.codec}",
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
                onSettingsChange = onSettingsChange,
                isStreaming = isStreaming,
                onLiveBitrateChange = { kbps ->
                    if (rtmpCamera.isStreaming) rtmpCamera.setVideoBitrateOnFly(kbps * 1000)
                }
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
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp)
            Text(subtitle, color = PrismMuted, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun StreamSettingsSheet(
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit,
    isStreaming: Boolean,
    onLiveBitrateChange: (Int) -> Unit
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

        Text("Quality preset", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PresetChip("Low 720p", "720p", 30, 2500, settings, onSettingsChange)
            PresetChip("Medium 1080p", "1080p", 30, 4500, settings, onSettingsChange)
            PresetChip("High 1080p60", "1080p", 60, 6500, settings, onSettingsChange)
        }
        Spacer(Modifier.height(12.dp))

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
        Text(
            text = "Endpoint: ${settings.rtmpUrl.trim().trimEnd('/')}/${settings.streamKey.trim()}",
            color = PrismMuted,
            fontSize = 11.sp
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

        Text("Codec", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CODEC_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.codec == option,
                    onClick = { onSettingsChange(settings.copy(codec = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Text(
            text = "Bitrate: ${settings.bitrateKbps} kbps" + if (isStreaming) " (applies live)" else "",
            color = PrismMuted,
            fontSize = 12.sp
        )
        Slider(
            value = settings.bitrateKbps.toFloat(),
            onValueChange = {
                val kbps = it.toInt()
                onSettingsChange(settings.copy(bitrateKbps = kbps))
                onLiveBitrateChange(kbps)
            },
            valueRange = 500f..12000f
        )
        Spacer(Modifier.height(6.dp))

        Text("Zoom: ${(settings.zoom * 4).toInt()}x", color = PrismMuted, fontSize = 12.sp)
        Slider(
            value = settings.zoom,
            onValueChange = { onSettingsChange(settings.copy(zoom = it)) },
            valueRange = 0f..1f
        )
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Echo canceler",
            subtitle = "Reduce echo in the microphone audio",
            checked = settings.echoCanceler,
            onChange = { onSettingsChange(settings.copy(echoCanceler = it)) }
        )
        ToggleRow(
            title = "Noise suppressor",
            subtitle = "Reduce background noise",
            checked = settings.noiseSuppressor,
            onChange = { onSettingsChange(settings.copy(noiseSuppressor = it)) }
        )
        ToggleRow(
            title = "Auto reconnect",
            subtitle = "Retry up to 3 times when the connection fails",
            checked = settings.autoReconnect,
            onChange = { onSettingsChange(settings.copy(autoReconnect = it)) }
        )
        ToggleRow(
            title = "Countdown before going live",
            subtitle = "3 second countdown when you press LIVE",
            checked = settings.countdown,
            onChange = { onSettingsChange(settings.copy(countdown = it)) }
        )
        Spacer(Modifier.height(10.dp))

        Text("Video filter", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FILTER_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.filter == option,
                    onClick = { onSettingsChange(settings.copy(filter = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Text("Auto stop after", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AUTO_STOP_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.autoStopMinutes == option,
                    onClick = { onSettingsChange(settings.copy(autoStopMinutes = option)) },
                    label = { Text(if (option == 0) "Off" else "${option}m") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Mirror video",
            subtitle = "Flip the video horizontally",
            checked = settings.mirror,
            onChange = { onSettingsChange(settings.copy(mirror = it)) }
        )
        ToggleRow(
            title = "Mute video",
            subtitle = "Send audio only (camera frame frozen)",
            checked = settings.muteVideo,
            onChange = { onSettingsChange(settings.copy(muteVideo = it)) }
        )

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Resolution / FPS / codec changes apply the next time you go live.",
            color = PrismMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun PresetChip(
    label: String,
    resolution: String,
    fps: Int,
    bitrateKbps: Int,
    settings: StreamSettings,
    onSettingsChange: (StreamSettings) -> Unit
) {
    FilterChip(
        selected = settings.resolution == resolution && settings.fps == fps && settings.bitrateKbps == bitrateKbps,
        onClick = {
            onSettingsChange(settings.copy(resolution = resolution, fps = fps, bitrateKbps = bitrateKbps))
        },
        label = { Text(label) }
    )
}
