package com.prismlite.app.model

data class StreamSettings(
    val rtmpUrl: String = "rtmp://live.example.com/app",
    val streamKey: String = "",
    val resolution: String = "1080p",
    val fps: Int = 30,
    val bitrateKbps: Int = 4000,
    val overlayText: String = "@prismlite",
    val showOverlay: Boolean = true,
    val zoom: Float = 0f,
    val echoCanceler: Boolean = false,
    val noiseSuppressor: Boolean = false,
    val codec: String = "H264",
    val autoReconnect: Boolean = true,
    val countdown: Boolean = true,
    val filter: String = "none",
    val mirror: Boolean = false,
    val muteVideo: Boolean = false,
    val autoStopMinutes: Int = 0,
    val overlaySize: Int = 16,
    val overlayPosition: String = "bottom",
    val overlayColor: String = "white",
    val beep: Boolean = true,
    val vibrate: Boolean = true,
    val countdownSeconds: Int = 3,
    val autoRecord: Boolean = false,
    val saveToGallery: Boolean = true,
    val keepScreenOn: Boolean = true,
    val screenAudio: String = "mic",
    val muteAudio: Boolean = false,
    val customResolution: Boolean = false,
    val customWidth: Int = 1280,
    val customHeight: Int = 720,
    val rotation: Int = 90,
    val stopRecordOnStop: Boolean = true,
    val showClock: Boolean = false,
    val reconnectDelaySec: Int = 3,
    val autoFocus: Boolean = true,
    val stabilization: Boolean = false,
    val opticalStabilization: Boolean = false,
    val showStats: Boolean = false,
    val filterLevel: Float = 1f,
    val protocol: String = "RTMP",
    val maxRecordings: Int = 0,
    val exposure: Int = 0,
    val lowBatteryStop: Int = 0,
    val showTimer: Boolean = false,
    val multiEnabled: Boolean = false,
    val multiUrl: String = "",
    val multiKey: String = "",
    val screenOrientation: String = "auto"
)

val RESOLUTION_OPTIONS = listOf("720p", "1080p", "1440p")
val FPS_OPTIONS = listOf(15, 24, 30, 60)
val CODEC_OPTIONS = listOf("H264", "H265")
val FILTER_OPTIONS = listOf(
    "none", "beauty", "grey", "negative", "sepia", "saturation",
    "brightness", "contrast", "temperature", "cartoon"
)
val AUTO_STOP_OPTIONS = listOf(0, 5, 15, 30)
val OVERLAY_SIZE_OPTIONS = listOf(12, 16, 24)
val OVERLAY_POSITION_OPTIONS = listOf("top", "bottom")
val OVERLAY_COLOR_OPTIONS = listOf("white", "black", "yellow")
val COUNTDOWN_OPTIONS = listOf(3, 5, 10, 15)
val SCREEN_AUDIO_OPTIONS = listOf("mic", "internal", "mix")
val ROTATION_OPTIONS = listOf(90, 0)
val RECONNECT_DELAY_OPTIONS = listOf(2, 5, 10)
val PROTOCOL_OPTIONS = listOf("RTMP", "RTSP", "SRT")
val MAX_RECORDINGS_OPTIONS = listOf(0, 5, 10, 20)
val LOW_BATTERY_OPTIONS = listOf(0, 15, 20, 30)
val SCREEN_ORIENTATION_OPTIONS = listOf("auto", "portrait", "landscape")
