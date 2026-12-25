package com.prismlite.app.model

data class StreamSettings(
    val rtmpUrl: String = "rtmp://live.example.com/app",
    val streamKey: String = "",
    val resolution: String = "1080p",
    val fps: Int = 30,
    val bitrateKbps: Int = 4000,
    val overlayText: String = "@prismlite",
    val showOverlay: Boolean = true
)

val RESOLUTION_OPTIONS = listOf("720p", "1080p", "1440p")
val FPS_OPTIONS = listOf(24, 30, 60)
