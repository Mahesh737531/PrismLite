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
    val countdown: Boolean = true
)

val RESOLUTION_OPTIONS = listOf("720p", "1080p", "1440p")
val FPS_OPTIONS = listOf(24, 30, 60)
val CODEC_OPTIONS = listOf("H264", "H265")
