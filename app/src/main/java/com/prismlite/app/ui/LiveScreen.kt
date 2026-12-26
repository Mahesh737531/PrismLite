package com.prismlite.app.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.content.ContentValues
import android.content.Context
import android.provider.MediaStore
import android.graphics.Bitmap
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.media.ToneGenerator
import android.os.BatteryManager
import android.os.StatFs
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.pedro.common.AudioCodec
import com.pedro.common.ConnectChecker
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.video.CameraHelper
import com.pedro.encoder.input.video.CameraOpenException
import com.pedro.encoder.input.gl.render.filters.BeautyFilterRender
import com.pedro.encoder.input.gl.render.filters.BrightnessFilterRender
import com.pedro.encoder.input.gl.render.filters.CartoonFilterRender
import com.pedro.encoder.input.gl.render.filters.ContrastFilterRender
import com.pedro.encoder.input.gl.render.filters.GreyScaleFilterRender
import com.pedro.encoder.input.gl.render.filters.NegativeFilterRender
import com.pedro.encoder.input.gl.render.filters.SaturationFilterRender
import com.pedro.encoder.input.gl.render.filters.SepiaFilterRender
import com.pedro.encoder.input.gl.render.filters.TemperatureFilterRender
import com.pedro.library.base.recording.RecordController
import com.pedro.library.base.Camera2Base
import com.pedro.library.multiple.MultiCamera2
import com.pedro.library.multiple.MultiType
import com.pedro.library.rtmp.RtmpCamera2
import com.pedro.library.rtsp.RtspCamera2
import com.pedro.library.srt.SrtCamera2
import com.pedro.library.view.OpenGlView
import com.prismlite.app.ScreenCastService
import com.prismlite.app.model.AUTO_STOP_OPTIONS
import com.prismlite.app.model.OVERLAY_COLOR_OPTIONS
import com.prismlite.app.model.OVERLAY_POSITION_OPTIONS
import com.prismlite.app.model.LOW_BATTERY_OPTIONS
import com.prismlite.app.model.MAX_RECORDINGS_OPTIONS
import com.prismlite.app.model.OVERLAY_SIZE_OPTIONS
import com.prismlite.app.model.PROTOCOL_OPTIONS
import com.prismlite.app.model.ProfileStore
import com.prismlite.app.model.RECONNECT_DELAY_OPTIONS
import com.prismlite.app.model.ROTATION_OPTIONS
import com.prismlite.app.model.StreamProfile
import com.prismlite.app.model.SCREEN_AUDIO_OPTIONS
import com.prismlite.app.model.SCREEN_ORIENTATION_OPTIONS
import com.prismlite.app.model.CODEC_OPTIONS
import com.prismlite.app.model.COUNTDOWN_OPTIONS
import com.prismlite.app.model.FILTER_OPTIONS
import com.prismlite.app.model.FPS_OPTIONS
import com.prismlite.app.model.RESOLUTION_OPTIONS
import com.prismlite.app.model.StreamHistory
import com.prismlite.app.model.StreamSettings
import com.prismlite.app.ui.theme.PrismMuted
import com.prismlite.app.ui.theme.PrismPink
import com.prismlite.app.ui.theme.PrismSurface
import com.prismlite.app.ui.theme.PrismSurfaceVariant
import com.prismlite.app.ui.theme.PrismViolet
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private fun resolutionSize(resolution: String): Pair<Int, Int> = when (resolution) {
    "1440p" -> 2560 to 1440
    "720p" -> 1280 to 720
    "480p" -> 854 to 480
    "360p" -> 640 to 360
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

    var isStreaming by remember { mutableStateOf(ScreenCastService.lastStreaming) }
    var isRecording by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf(ScreenCastService.lastStatus.ifEmpty { "Idle" }) }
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
    var congested by remember { mutableStateOf(false) }
    var recordFile by remember { mutableStateOf<File?>(null) }
    var screenMode by remember {
        mutableStateOf(ScreenCastService.isCasting || settings.mode == "screen")
    }
    var clock by remember { mutableStateOf("") }
    var fpsActual by remember { mutableStateOf(0L) }
    var lastFrames by remember { mutableStateOf(0L) }
    var kbpsActual by remember { mutableStateOf(0L) }
    var lastBytes by remember { mutableStateOf(0L) }
    var netLabel by remember { mutableStateOf("") }
    var batteryPct by remember { mutableStateOf(-1) }
    var exposureMin by remember { mutableStateOf(0) }
    var exposureMax by remember { mutableStateOf(0) }
    var multiStatus by remember { mutableStateOf("") }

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

    val multiChecker = remember {
        object : ConnectChecker {
            override fun onConnectionStarted(url: String) {
                multiStatus = "2: connecting…"
            }

            override fun onConnectionSuccess() {
                multiStatus = "2: Live"
            }

            override fun onConnectionFailed(reason: String) {
                multiStatus = "2: failed ($reason)"
            }

            override fun onDisconnect() {
                multiStatus = "2: disconnected"
            }

            override fun onAuthError() {
                multiStatus = "2: auth error"
            }

            override fun onAuthSuccess() {
                multiStatus = "2: auth OK"
            }
        }
    }

    val openGlView = remember { OpenGlView(context) }
    val rtmpCamera: Camera2Base = remember(settings.protocol, settings.multiEnabled) {
        when {
            settings.multiEnabled && settings.protocol == "RTMP" ->
                MultiCamera2(openGlView, arrayOf(connectChecker, multiChecker), null, null, null)
            settings.protocol == "RTSP" -> RtspCamera2(openGlView, connectChecker)
            settings.protocol == "SRT" -> SrtCamera2(openGlView, connectChecker)
            else -> RtmpCamera2(openGlView, connectChecker)
        }
    }

    LaunchedEffect(Unit) {
        rtmpCamera.setAudioCodec(AudioCodec.AAC)
    }

    LaunchedEffect(settings.protocol) {
        runCatching { if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview() }
        preparedKey = null
    }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull()
    }

    fun beep() {
        if (!settings.beep) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 180) }
    }

    fun vibrateNow() {
        if (!settings.vibrate) return
        runCatching {
            val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    fun saveToGallery(file: File, mime: String) {
        if (!settings.saveToGallery) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        runCatching {
            val isVideo = mime.startsWith("video")
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    if (isVideo) "Movies/PrismLite" else "Pictures/PrismLite"
                )
            }
            val collection =
                if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val uri = context.contentResolver.insert(collection, values)
            uri?.let { outUri ->
                context.contentResolver.openOutputStream(outUri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out) }
                }
            }
        }
    }

    fun freeSpaceMb(): Long {
        return try {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            StatFs(dir.path).availableBytes / 1024 / 1024
        } catch (e: Exception) {
            -1
        }
    }

    fun startRecording() {
        if (rtmpCamera.isRecording) return
        val free = freeSpaceMb()
        if (free in 0..200) {
            status = "Low storage: ${free} MB left"
            return
        }
        val dir = File(context.getExternalFilesDir(null), "recordings").apply { mkdirs() }
        val file = File(dir, "PRISM_${System.currentTimeMillis()}.mp4")
        try {
            rtmpCamera.startRecord(file.absolutePath) { recordStatus ->
                isRecording = recordStatus == RecordController.Status.RECORDING
            }
            recordFile = file
            isRecording = true
            isPaused = false
            status = "Recording…"
        } catch (e: Exception) {
            status = "Record failed: ${e.message}"
        }
    }

    fun networkLabel(): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            when {
                caps == null -> "offline"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WiFi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "other"
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun batteryPercent(): Int {
        return try {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (e: Exception) {
            -1
        }
    }

    fun cleanupRecordings() {
        if (settings.maxRecordings <= 0) return
        runCatching {
            val dir = File(context.getExternalFilesDir(null), "recordings")
            val files = dir.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".mp4") }
                ?.sortedByDescending { it.lastModified() } ?: return
            files.drop(settings.maxRecordings).forEach { runCatching { it.delete() } }
        }
    }

    fun stopRecording() {
        runCatching { rtmpCamera.stopRecord() }
        isRecording = false
        isPaused = false
        status = "Recording stopped"
        recordFile?.let { file ->
            saveToGallery(file, "video/mp4")
        }
        recordFile = null
        cleanupRecordings()
    }

    fun stopAllStreams() {
        val multi = rtmpCamera as? MultiCamera2
        if (multi != null) {
            runCatching { multi.stopStream(MultiType.RTMP, 0) }
            runCatching { multi.stopStream(MultiType.RTMP, 1) }
        } else {
            runCatching { rtmpCamera.stopStream() }
        }
        multiStatus = ""
    }

    fun addHistory() {
        if (elapsed > 0) {
            val stamp = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
            StreamHistory.add(
                context,
                "$stamp · ${formatElapsed(elapsed)} · ${settings.resolution} · ${settings.codec} · " +
                    "${"%.1f".format(bytesSent / 1024.0 / 1024.0)} MB"
            )
        }
    }

    fun applyFilter(name: String) {
        val gl = rtmpCamera.getGlInterface()
        val level = settings.filterLevel
        when (name) {
            "beauty" -> gl.setFilter(BeautyFilterRender())
            "grey" -> gl.setFilter(GreyScaleFilterRender())
            "negative" -> gl.setFilter(NegativeFilterRender())
            "sepia" -> gl.setFilter(SepiaFilterRender())
            "saturation" -> gl.setFilter(SaturationFilterRender().apply { saturation = level })
            "brightness" -> gl.setFilter(BrightnessFilterRender().apply { brightness = level })
            "contrast" -> gl.setFilter(ContrastFilterRender().apply { contrast = level })
            "temperature" -> gl.setFilter(TemperatureFilterRender().apply { temperature = level })
            "cartoon" -> gl.setFilter(CartoonFilterRender())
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
                    saveToGallery(file, "image/png")
                    status = "Photo saved"
                }
            }
        } catch (e: Exception) {
            status = "Screenshot failed: ${e.message}"
        }
    }

    fun currentSize(): Pair<Int, Int> =
        if (settings.customResolution) settings.customWidth to settings.customHeight
        else resolutionSize(settings.resolution)

    fun configKey(): String =
        "${settings.resolution}-${settings.customResolution}-${settings.customWidth}x${settings.customHeight}-${settings.fps}-${settings.bitrateKbps}-${settings.codec}-${settings.keyframeSec}-${settings.echoCanceler}-${settings.noiseSuppressor}-${settings.rotation}-${facing.name}"

    fun prepareStream(): Boolean {
        if (!hasPermissions) return false
        val (w, h) = currentSize()
        val rotation = settings.rotation
        if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview()
        rtmpCamera.setVideoCodec(if (settings.codec == "H265") VideoCodec.H265 else VideoCodec.H264)
        val audioOk = rtmpCamera.prepareAudio(
            128 * 1024, 44100, true, settings.echoCanceler, settings.noiseSuppressor
        )
        val videoOk = rtmpCamera.prepareVideo(
            w, h, settings.fps, settings.bitrateKbps * 1000, settings.keyframeSec, rotation
        )
        if (!audioOk || !videoOk) {
            status = "Prepare failed - try 720p / lower bitrate"
            preparedKey = null
            return false
        }
        rtmpCamera.startPreview(facing)
        rtmpCamera.setZoom(settings.zoom)
        runCatching {
            exposureMin = rtmpCamera.getMinExposure()
            exposureMax = rtmpCamera.getMaxExposure()
        }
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
            lower.startsWith("rtsps://") -> "rtsps://" + base.substring(8)
            lower.startsWith("rtsp://") -> "rtsp://" + base.substring(7)
            lower.startsWith("srt://") -> "srt://" + base.substring(6)
            else -> return null
        }
        return when {
            key.isEmpty() -> normalized.trimEnd('/')
            normalized.trimEnd('/').endsWith("/$key") -> normalized
            else -> normalized.trimEnd('/') + "/" + key
        }
    }

    fun buildSecondUrl(): String? {
        val base = settings.multiUrl.trim().replace(Regex("\\s+"), "")
        val key = settings.multiKey.trim().replace(Regex("\\s+"), "")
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
            status = "URL must start with rtmp://, rtsp:// or srt://"
            return
        }
        val uri = android.net.Uri.parse(url)
        if (uri.host.isNullOrEmpty() || uri.pathSegments.size < 2) {
            status = "Bad URL: $url"
            return
        }
        if (preparedKey != configKey() && !prepareStream()) return
        try {
            val multi = rtmpCamera as? MultiCamera2
            if (multi != null) {
                val url2 = buildSecondUrl()
                if (url2 == null) {
                    status = "Second RTMP URL required for multistream"
                    return
                }
                multi.startStream(MultiType.RTMP, 0, url)
                multi.startStream(MultiType.RTMP, 1, url2)
                multiStatus = "2: connecting…"
            } else {
                rtmpCamera.startStream(url)
            }
            status = "Connecting…"
            beep()
            vibrateNow()
            if (settings.autoRecord) startRecording()
        } catch (e: Exception) {
            status = "Start failed: ${e.message}"
        }
    }

    val screenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val url = buildStreamUrl()
            if (url == null) {
                status = "URL must start with rtmp://, rtsp:// or srt://"
            } else {
                runCatching { if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview() }
                val dm = context.resources.displayMetrics
                val dw = dm.widthPixels
                val dh = dm.heightPixels
                val landscape = when (settings.screenOrientation) {
                    "landscape" -> true
                    "portrait" -> false
                    else -> dw > dh
                }
                val shortSide = minOf(dw, dh).toFloat()
                val longSide = maxOf(dw, dh).toFloat()
                val targetShort = when (settings.resolution) {
                    "720p" -> 720f
                    "1440p" -> 1440f
                    else -> 1080f
                }
                val scale = targetShort / shortSide
                val longPx = ((longSide * scale).toInt() / 2) * 2
                val shortPx = ((shortSide * scale).toInt() / 2) * 2
                val w = longPx
                val h = shortPx
                val screenRotation = if (landscape) 0 else 90
                val intent = Intent(context, ScreenCastService::class.java).apply {
                    action = ScreenCastService.ACTION_START
                    putExtra(ScreenCastService.EXTRA_RESULT_CODE, result.resultCode)
                    putExtra(ScreenCastService.EXTRA_DATA, result.data)
                    putExtra(ScreenCastService.EXTRA_URL, url)
                    putExtra(ScreenCastService.EXTRA_WIDTH, w)
                    putExtra(ScreenCastService.EXTRA_HEIGHT, h)
                    putExtra(ScreenCastService.EXTRA_FPS, settings.fps)
                    putExtra(ScreenCastService.EXTRA_BITRATE, settings.bitrateKbps * 1000)
                    putExtra(ScreenCastService.EXTRA_CODEC, settings.codec)
                    putExtra(ScreenCastService.EXTRA_SCREEN_AUDIO, settings.screenAudio)
                    putExtra(ScreenCastService.EXTRA_ROTATION, screenRotation)
                    putExtra(ScreenCastService.EXTRA_RESOLUTION, settings.resolution)
                }
                ContextCompat.startForegroundService(context, intent)
                screenMode = true
                status = "Starting screen cast…"
            }
        } else {
            status = "Screen capture denied"
        }
    }

    fun requestScreenCast() {
        if (!hasPermissions) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !android.provider.Settings.canDrawOverlays(context)
        ) {
            status = "Grant 'Display over other apps' for the floating control"
            runCatching {
                context.startActivity(
                    Intent(
                        android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:" + context.packageName)
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
            return
        }
        val url = buildStreamUrl()
        if (url == null) {
            status = "URL must start with rtmp://, rtsp:// or srt://"
            return
        }
        val uri = android.net.Uri.parse(url)
        if (uri.host.isNullOrEmpty() || uri.pathSegments.size < 2) {
            status = "Bad URL: $url"
            return
        }
        runCatching {
            val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            screenLauncher.launch(mpm.createScreenCaptureIntent())
        }.onFailure { status = "Screen capture unavailable: ${it.message}" }
    }

    fun stopScreenCast() {
        runCatching {
            context.startService(Intent(context, ScreenCastService::class.java).apply {
                action = ScreenCastService.ACTION_STOP
            })
        }
        screenMode = false
        isStreaming = false
        status = "Stopped"
    }

    LaunchedEffect(hasPermissions) {
        if (hasPermissions) prepareStream()
    }

    LaunchedEffect(isStreaming, isRecording, settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn && (isStreaming || isRecording)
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

    LaunchedEffect(settings.filter, settings.filterLevel) {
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

    LaunchedEffect(settings.muteAudio) {
        runCatching {
            if (settings.muteAudio) rtmpCamera.disableAudio() else rtmpCamera.enableAudio()
        }
    }

    LaunchedEffect(isStreaming) {
        if (isStreaming) {
            while (true) {
                delay(1000)
                runCatching {
                    val client = (rtmpCamera as? MultiCamera2)?.getStreamClient(MultiType.RTMP, 0)
                        ?: rtmpCamera.getStreamClient()
                    bytesSent = client.getBytesSend()
                    droppedFrames = client.getDroppedVideoFrames()
                    congested = client.hasCongestion()
                    val frames = client.getSentVideoFrames()
                    fpsActual = (frames - lastFrames).coerceAtLeast(0L)
                    lastFrames = frames
                    kbpsActual = ((bytesSent - lastBytes) * 8 / 1000).coerceAtLeast(0L)
                    lastBytes = bytesSent
                    netLabel = networkLabel()
                    batteryPct = batteryPercent()
                }
            }
        } else {
            bytesSent = 0L
            droppedFrames = 0L
            fpsActual = 0L
            lastFrames = 0L
            kbpsActual = 0L
            lastBytes = 0L
        }
    }

    LaunchedEffect(settings.exposure) {
        runCatching { rtmpCamera.setExposure(settings.exposure) }
    }

    LaunchedEffect(settings.autoFocus, settings.focusMode) {
        runCatching {
            if (settings.autoFocus && settings.focusMode == "AF") rtmpCamera.enableAutoFocus()
            else rtmpCamera.disableAutoFocus()
        }
    }

    LaunchedEffect(settings.stabilization) {
        runCatching {
            if (settings.stabilization) rtmpCamera.enableVideoStabilization()
            else rtmpCamera.disableVideoStabilization()
        }
    }

    LaunchedEffect(settings.opticalStabilization) {
        runCatching {
            if (settings.opticalStabilization) rtmpCamera.enableOpticalVideoStabilization()
            else rtmpCamera.disableOpticalVideoStabilization()
        }
    }

    LaunchedEffect(settings.showClock) {
        if (settings.showClock) {
            while (true) {
                clock = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                delay(1000)
            }
        } else {
            clock = ""
        }
    }

    LaunchedEffect(batteryPct, isStreaming) {
        if (isStreaming && settings.lowBatteryStop > 0 && batteryPct in 1 until settings.lowBatteryStop) {
            stopAllStreams()
            addHistory()
            isStreaming = false
            status = "Auto-stopped: battery ${batteryPct}%"
        }
    }

    LaunchedEffect(elapsed) {
        if (settings.autoStopMinutes > 0 && isStreaming && elapsed >= settings.autoStopMinutes * 60) {
            stopAllStreams()
            addHistory()
            isStreaming = false
            status = "Auto-stopped after ${settings.autoStopMinutes} min"
        }
    }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            beep()
            delay(1000)
            countdown -= 1
            if (countdown == 0) startStreamNow()
        }
    }

    LaunchedEffect(reconnectTick) {
        if (reconnectTick == 0) return@LaunchedEffect
        delay(settings.reconnectDelaySec * 1000L)
        val url = buildStreamUrl() ?: return@LaunchedEffect
        try {
            if (rtmpCamera.isStreaming) stopAllStreams()
            status = "Reconnecting (${retries}/3)…"
            rtmpCamera.startStream(url)
        } catch (e: Exception) {
            status = "Reconnect failed: ${e.message}"
        }
    }

    DisposableEffect(Unit) {
        ScreenCastService.listener = { s, streaming ->
            status = s
            isStreaming = streaming
        }
        onDispose {
            ScreenCastService.listener = null
            runCatching { if (lanternOn) rtmpCamera.disableLantern() }
            runCatching { toneGenerator?.release() }
            view.keepScreenOn = false
            runCatching { if (rtmpCamera.isRecording) rtmpCamera.stopRecord() }
            runCatching { if (rtmpCamera.isStreaming) stopAllStreams() }
            runCatching { if (rtmpCamera.isOnPreview) rtmpCamera.stopPreview() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoomChange, _ ->
                    if (!screenMode) {
                        val newZoom = (settings.zoom * 4f * zoomChange).coerceIn(0f, 4f) / 4f
                        onSettingsChange(settings.copy(zoom = newZoom))
                        runCatching { rtmpCamera.setZoom(newZoom) }
                    }
                }
            }
    ) {
        if (!screenMode) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { openGlView }
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Screen cast running — switch to your app to show it",
                    color = PrismMuted,
                    fontSize = 13.sp
                )
            }
        }

        if (!hasPermissions) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Camera and microphone permission required", color = Color.White, fontSize = 14.sp)
            }
        }

        if (settings.showOverlay && settings.overlayText.isNotBlank()) {
            val overlayColor = when (settings.overlayColor) {
                "black" -> Color.Black
                "yellow" -> Color.Yellow
                else -> Color.White
            }
            val overlayAlign =
                if (settings.overlayPosition == "top") Alignment.TopStart else Alignment.BottomStart
            val overlayPadding = if (settings.overlayPosition == "top") {
                Modifier.statusBarsPadding().padding(start = 20.dp, top = 64.dp)
            } else {
                Modifier.navigationBarsPadding().padding(start = 20.dp, bottom = 200.dp)
            }
            Text(
                text = settings.overlayText,
                color = overlayColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = settings.overlaySize.sp,
                modifier = Modifier.align(overlayAlign).then(overlayPadding)
            )
        }

        if (settings.showTimer && isStreaming) {
            Text(
                text = "● LIVE ${formatElapsed(elapsed)}",
                color = PrismPink,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 16.dp, top = 56.dp)
            )
        }

        if (settings.showStats && isStreaming) {
            Text(
                text = "$fpsActual fps · $kbpsActual kbps",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 56.dp)
            )
        }

        if (settings.showClock && clock.isNotBlank()) {
            Text(
                text = clock,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(end = 16.dp, top = 56.dp)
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
                        onSettingsChange(settings.copy(zoom = 0f))
                        rtmpCamera.setZoom(0f)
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
                ModeChip("Camera", selected = !screenMode, onClick = { if (screenMode) stopScreenCast() })
                ModeChip("Screen", selected = screenMode, onClick = { if (!screenMode) requestScreenCast() })
                ModeChip("VTuber", selected = false, onClick = { })
            }
            Spacer(Modifier.height(12.dp))

            Text(
                text = if (isStreaming) "● $status  ${formatElapsed(elapsed)}" else status,
                color = if (isStreaming) PrismPink else PrismMuted,
                fontSize = 12.sp
            )
            if (isStreaming && settings.lowBatteryStop > 0 && batteryPct in 1 until settings.lowBatteryStop) {
                Text(
                    text = "Low battery (${batteryPct}%) — stream will stop",
                    color = Color(0xFFFFC107),
                    fontSize = 11.sp
                )
            }
            if (multiStatus.isNotEmpty()) {
                Text(text = multiStatus, color = PrismMuted, fontSize = 11.sp)
            }
            if (isStreaming && netLabel == "Mobile") {
                Text(
                    text = "Mobile data — streaming uses your data plan",
                    color = Color(0xFFFFC107),
                    fontSize = 11.sp
                )
            }
            if (isStreaming) {
                Text(
                    text = "sent ${"%.2f".format(bytesSent / 1024.0 / 1024.0)} MB · $fpsActual fps · $kbpsActual/${settings.bitrateKbps} kbps · dropped $droppedFrames" +
                        (if (congested) " · congested" else "") +
                        (if (netLabel.isNotEmpty()) " · $netLabel" else "") +
                        (if (batteryPct >= 0) " · ${batteryPct}%" else ""),
                    color = PrismMuted,
                    fontSize = 11.sp
                )
            }
            if (status.startsWith("Failed") || status.startsWith("Reconnect failed")) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Retry",
                    color = PrismPink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, PrismPink, RoundedCornerShape(50))
                        .clickable {
                            retries = 0
                            startStreamNow()
                        }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                IconButton(onClick = {
                    if (rtmpCamera.isRecording) stopRecording() else startRecording()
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
                            if (screenMode) {
                                stopScreenCast()
                            } else if (rtmpCamera.isStreaming) {
                                runCatching { stopAllStreams() }
                                    .onFailure { status = "Stop error: ${it.message}" }
                                beep()
                                vibrateNow()
                                addHistory()
                                if (settings.stopRecordOnStop && rtmpCamera.isRecording) stopRecording()
                                isStreaming = false
                                countdown = 0
                                preparedKey = null
                                status = "Stopped"
                            } else if (countdown > 0) {
                                countdown = 0
                                status = "Cancelled"
                            } else if (settings.countdown) {
                                status = "Starting in ${settings.countdownSeconds}…"
                                countdown = settings.countdownSeconds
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
                exposureMin = exposureMin,
                exposureMax = exposureMax,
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
    exposureMin: Int,
    exposureMax: Int,
    onLiveBitrateChange: (Int) -> Unit
) {
    var showKey by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var profiles by remember { mutableStateOf(ProfileStore.list(context)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Stream settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(16.dp))

        ToggleRow(
            title = "Multistream (2 RTMP destinations)",
            subtitle = "Send the same stream to a second RTMP URL at the same time (camera mode)",
            checked = settings.multiEnabled,
            onChange = { onSettingsChange(settings.copy(multiEnabled = it)) }
        )
        if (settings.multiEnabled) {
            OutlinedTextField(
                value = settings.multiUrl,
                onValueChange = { onSettingsChange(settings.copy(multiUrl = it)) },
                label = { Text("Second RTMP URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = settings.multiKey,
                onValueChange = { onSettingsChange(settings.copy(multiKey = it)) },
                label = { Text("Second stream key") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
        }

        Text("Protocol (camera mode)", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PROTOCOL_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.protocol == option,
                    onClick = { onSettingsChange(settings.copy(protocol = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))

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
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Endpoint: ${settings.rtmpUrl.trim().trimEnd('/')}/${if (showKey) settings.streamKey.trim() else "••••••"}",
                color = PrismMuted,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (showKey) "Hide key" else "Show key",
                color = PrismPink,
                fontSize = 11.sp,
                modifier = Modifier
                    .clickable { showKey = !showKey }
                    .padding(start = 8.dp)
            )
            Text(
                text = "Copy",
                color = PrismPink,
                fontSize = 11.sp,
                modifier = Modifier
                    .clickable {
                        clipboard.setText(
                            AnnotatedString(
                                settings.rtmpUrl.trim().trimEnd('/') + "/" + settings.streamKey.trim()
                            )
                        )
                    }
                    .padding(start = 8.dp)
            )
        }
        Spacer(Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Save profile",
                color = PrismPink,
                fontSize = 11.sp,
                modifier = Modifier
                    .clickable {
                        val host = android.net.Uri.parse(settings.rtmpUrl.trim())
                            .host?.substringBefore('.') ?: "profile"
                        ProfileStore.add(
                            context,
                            StreamProfile(host, settings.rtmpUrl.trim(), settings.streamKey.trim())
                        )
                        profiles = ProfileStore.list(context)
                    }
                    .padding(end = 12.dp)
            )
            profiles.take(4).forEach { profile ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.name,
                        color = Color.White,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                onSettingsChange(
                                    settings.copy(rtmpUrl = profile.url, streamKey = profile.key)
                                )
                            }
                            .padding(end = 4.dp)
                    )
                    Text(
                        text = "x",
                        color = PrismPink,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                ProfileStore.remove(context, profile)
                                profiles = ProfileStore.list(context)
                            }
                            .padding(end = 8.dp)
                    )
                }
            }
        }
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

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Zoom: ${(settings.zoom * 4).toInt()}x",
                color = PrismMuted,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            if (settings.zoom > 0f) {
                Text(
                    "Reset zoom",
                    color = PrismPink,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable { onSettingsChange(settings.copy(zoom = 0f)) }
                )
            }
        }
        Slider(
            value = settings.zoom,
            onValueChange = { onSettingsChange(settings.copy(zoom = it)) },
            valueRange = 0f..1f
        )
        Spacer(Modifier.height(8.dp))

        if (exposureMax > exposureMin) {
            Text("Exposure: ${settings.exposure}", color = PrismMuted, fontSize = 12.sp)
            Slider(
                value = settings.exposure.toFloat(),
                onValueChange = { onSettingsChange(settings.copy(exposure = it.toInt())) },
                valueRange = exposureMin.toFloat()..exposureMax.toFloat()
            )
            Spacer(Modifier.height(6.dp))
        }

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
            subtitle = "Countdown when you press LIVE",
            checked = settings.countdown,
            onChange = { onSettingsChange(settings.copy(countdown = it)) }
        )
        if (settings.countdown) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                COUNTDOWN_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = settings.countdownSeconds == option,
                        onClick = { onSettingsChange(settings.copy(countdownSeconds = option)) },
                        label = { Text("${option}s") }
                    )
                }
            }
        }
        ToggleRow(
            title = "Auto record when live starts",
            subtitle = "Start MP4 recording together with the stream",
            checked = settings.autoRecord,
            onChange = { onSettingsChange(settings.copy(autoRecord = it)) }
        )
        ToggleRow(
            title = "Save to gallery",
            subtitle = "Copy recordings and photos to Movies / Pictures/PrismLite",
            checked = settings.saveToGallery,
            onChange = { onSettingsChange(settings.copy(saveToGallery = it)) }
        )
        ToggleRow(
            title = "Mute microphone",
            subtitle = "Send video without audio (camera mode)",
            checked = settings.muteAudio,
            onChange = { onSettingsChange(settings.copy(muteAudio = it)) }
        )
        ToggleRow(
            title = "Stop recording when stream stops",
            subtitle = "Finish the MP4 automatically when you press STOP",
            checked = settings.stopRecordOnStop,
            onChange = { onSettingsChange(settings.copy(stopRecordOnStop = it)) }
        )

        Text("Screen cast audio", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SCREEN_AUDIO_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.screenAudio == option,
                    onClick = { onSettingsChange(settings.copy(screenAudio = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        Text("Screen cast orientation", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SCREEN_ORIENTATION_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.screenOrientation == option,
                    onClick = { onSettingsChange(settings.copy(screenOrientation = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        Text("Rotation", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ROTATION_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.rotation == option,
                    onClick = { onSettingsChange(settings.copy(rotation = option)) },
                    label = { Text(if (option == 90) "Portrait 90°" else "Landscape 0°") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Custom resolution",
            subtitle = "Use your own width x height instead of the preset",
            checked = settings.customResolution,
            onChange = { onSettingsChange(settings.copy(customResolution = it)) }
        )
        if (settings.customResolution) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = settings.customWidth.toString(),
                    onValueChange = { v ->
                        v.toIntOrNull()?.let { onSettingsChange(settings.copy(customWidth = it)) }
                    },
                    label = { Text("Width") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = settings.customHeight.toString(),
                    onValueChange = { v ->
                        v.toIntOrNull()?.let { onSettingsChange(settings.copy(customHeight = it)) }
                    },
                    label = { Text("Height") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Auto focus",
            subtitle = "Continuous auto focus on the camera",
            checked = settings.autoFocus,
            onChange = { onSettingsChange(settings.copy(autoFocus = it)) }
        )
        ToggleRow(
            title = "Video stabilization",
            subtitle = "Enable camera video stabilization",
            checked = settings.stabilization,
            onChange = { onSettingsChange(settings.copy(stabilization = it)) }
        )
        ToggleRow(
            title = "Optical stabilization",
            subtitle = "Enable optical (OIS) stabilization when supported",
            checked = settings.opticalStabilization,
            onChange = { onSettingsChange(settings.copy(opticalStabilization = it)) }
        )
        ToggleRow(
            title = "Show stats on screen",
            subtitle = "Show fps and kbps on the live screen",
            checked = settings.showStats,
            onChange = { onSettingsChange(settings.copy(showStats = it)) }
        )
        ToggleRow(
            title = "Show timer on screen",
            subtitle = "Show a LIVE timer at the top left while streaming",
            checked = settings.showTimer,
            onChange = { onSettingsChange(settings.copy(showTimer = it)) }
        )

        Text("Auto stop on low battery", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LOW_BATTERY_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.lowBatteryStop == option,
                    onClick = { onSettingsChange(settings.copy(lowBatteryStop = option)) },
                    label = { Text(if (option == 0) "Off" else "$option%") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Show clock",
            subtitle = "Show the current time on the live screen",
            checked = settings.showClock,
            onChange = { onSettingsChange(settings.copy(showClock = it)) }
        )

        Text("Keep only last N recordings", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MAX_RECORDINGS_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.maxRecordings == option,
                    onClick = { onSettingsChange(settings.copy(maxRecordings = option)) },
                    label = { Text(if (option == 0) "Off" else "$option") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        Text("Reconnect delay", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RECONNECT_DELAY_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.reconnectDelaySec == option,
                    onClick = { onSettingsChange(settings.copy(reconnectDelaySec = option)) },
                    label = { Text("${option}s") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Keep screen on",
            subtitle = "Keep the screen on while streaming or recording",
            checked = settings.keepScreenOn,
            onChange = { onSettingsChange(settings.copy(keepScreenOn = it)) }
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

        Text("Filter intensity: ${"%.2f".format(settings.filterLevel)}", color = PrismMuted, fontSize = 12.sp)
        Slider(
            value = settings.filterLevel,
            onValueChange = { onSettingsChange(settings.copy(filterLevel = it)) },
            valueRange = 0f..2f
        )
        Spacer(Modifier.height(6.dp))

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
        Spacer(Modifier.height(10.dp))

        Text("Overlay size", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OVERLAY_SIZE_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.overlaySize == option,
                    onClick = { onSettingsChange(settings.copy(overlaySize = option)) },
                    label = { Text(if (option == 12) "Small" else if (option == 16) "Medium" else "Large") }
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        Text("Overlay position", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OVERLAY_POSITION_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.overlayPosition == option,
                    onClick = { onSettingsChange(settings.copy(overlayPosition = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        Text("Overlay color", color = PrismMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OVERLAY_COLOR_OPTIONS.forEach { option ->
                FilterChip(
                    selected = settings.overlayColor == option,
                    onClick = { onSettingsChange(settings.copy(overlayColor = option)) },
                    label = { Text(option) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        ToggleRow(
            title = "Show overlay",
            subtitle = "Show the overlay text on the live screen",
            checked = settings.showOverlay,
            onChange = { onSettingsChange(settings.copy(showOverlay = it)) }
        )
        ToggleRow(
            title = "Beep on start / stop",
            subtitle = "Short sound when the stream starts or stops",
            checked = settings.beep,
            onChange = { onSettingsChange(settings.copy(beep = it)) }
        )
        ToggleRow(
            title = "Vibrate on start / stop",
            subtitle = "Short vibration when the stream starts or stops",
            checked = settings.vibrate,
            onChange = { onSettingsChange(settings.copy(vibrate = it)) }
        )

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
