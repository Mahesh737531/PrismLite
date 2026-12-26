package com.prismlite.app.model

import android.content.Context

object SettingsStore {
    private const val PREFS = "prismlite_settings"

    fun load(context: Context): StreamSettings {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return StreamSettings(
            rtmpUrl = p.getString("rtmpUrl", "rtmp://live.example.com/app") ?: "rtmp://live.example.com/app",
            streamKey = p.getString("streamKey", "") ?: "",
            resolution = p.getString("resolution", "1080p") ?: "1080p",
            fps = p.getInt("fps", 30),
            bitrateKbps = p.getInt("bitrateKbps", 4000),
            overlayText = p.getString("overlayText", "@prismlite") ?: "@prismlite",
            showOverlay = p.getBoolean("showOverlay", true),
            zoom = p.getFloat("zoom", 0f),
            echoCanceler = p.getBoolean("echoCanceler", false),
            noiseSuppressor = p.getBoolean("noiseSuppressor", false),
            codec = p.getString("codec", "H264") ?: "H264",
            autoReconnect = p.getBoolean("autoReconnect", true),
            countdown = p.getBoolean("countdown", true),
            filter = p.getString("filter", "none") ?: "none",
            mirror = p.getBoolean("mirror", false),
            muteVideo = p.getBoolean("muteVideo", false),
            autoStopMinutes = p.getInt("autoStopMinutes", 0),
            overlaySize = p.getInt("overlaySize", 16),
            overlayPosition = p.getString("overlayPosition", "bottom") ?: "bottom",
            overlayColor = p.getString("overlayColor", "white") ?: "white",
            beep = p.getBoolean("beep", true),
            vibrate = p.getBoolean("vibrate", true),
            countdownSeconds = p.getInt("countdownSeconds", 3),
            autoRecord = p.getBoolean("autoRecord", false),
            saveToGallery = p.getBoolean("saveToGallery", true),
            keepScreenOn = p.getBoolean("keepScreenOn", true),
            screenAudio = p.getString("screenAudio", "mic") ?: "mic",
            muteAudio = p.getBoolean("muteAudio", false),
            customResolution = p.getBoolean("customResolution", false),
            customWidth = p.getInt("customWidth", 1280),
            customHeight = p.getInt("customHeight", 720),
            rotation = p.getInt("rotation", 90),
            stopRecordOnStop = p.getBoolean("stopRecordOnStop", true),
            showClock = p.getBoolean("showClock", false),
            reconnectDelaySec = p.getInt("reconnectDelaySec", 3),
            autoFocus = p.getBoolean("autoFocus", true),
            stabilization = p.getBoolean("stabilization", false),
            opticalStabilization = p.getBoolean("opticalStabilization", false),
            showStats = p.getBoolean("showStats", false),
            filterLevel = p.getFloat("filterLevel", 1f),
            protocol = p.getString("protocol", "RTMP") ?: "RTMP",
            maxRecordings = p.getInt("maxRecordings", 0),
            exposure = p.getInt("exposure", 0),
            lowBatteryStop = p.getInt("lowBatteryStop", 0),
            showTimer = p.getBoolean("showTimer", false),
            multiEnabled = p.getBoolean("multiEnabled", false),
            multiUrl = p.getString("multiUrl", "") ?: "",
            multiKey = p.getString("multiKey", "") ?: "",
            screenOrientation = p.getString("screenOrientation", "auto") ?: "auto",
            keyframeSec = p.getInt("keyframeSec", 2),
            videoQuality = p.getString("videoQuality", "Adaptive") ?: "Adaptive",
            streamName = p.getString("streamName", "KICK") ?: "KICK",
            aspectRatio = p.getString("aspectRatio", "16:9") ?: "16:9",
            mode = p.getString("mode", "camera") ?: "camera",
            focusMode = p.getString("focusMode", "AF") ?: "AF",
            screensaverOn = p.getBoolean("screensaverOn", false),
            screensaverStyle = p.getString("screensaverStyle", "STREAM STARTING SOON")
                ?: "STREAM STARTING SOON",
            useLiveStatusIndicator = p.getBoolean("useLiveStatusIndicator", true),
            bluetoothMic = p.getBoolean("bluetoothMic", false),
            useAccessibilityMic = p.getBoolean("useAccessibilityMic", false),
            saveLiveVideo = p.getBoolean("saveLiveVideo", false),
            chromaKey = p.getBoolean("chromaKey", false)
        )
    }

    fun save(context: Context, s: StreamSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("rtmpUrl", s.rtmpUrl)
            .putString("streamKey", s.streamKey)
            .putString("resolution", s.resolution)
            .putInt("fps", s.fps)
            .putInt("bitrateKbps", s.bitrateKbps)
            .putString("overlayText", s.overlayText)
            .putBoolean("showOverlay", s.showOverlay)
            .putFloat("zoom", s.zoom)
            .putBoolean("echoCanceler", s.echoCanceler)
            .putBoolean("noiseSuppressor", s.noiseSuppressor)
            .putString("codec", s.codec)
            .putBoolean("autoReconnect", s.autoReconnect)
            .putBoolean("countdown", s.countdown)
            .putString("filter", s.filter)
            .putBoolean("mirror", s.mirror)
            .putBoolean("muteVideo", s.muteVideo)
            .putInt("autoStopMinutes", s.autoStopMinutes)
            .putInt("overlaySize", s.overlaySize)
            .putString("overlayPosition", s.overlayPosition)
            .putString("overlayColor", s.overlayColor)
            .putBoolean("beep", s.beep)
            .putBoolean("vibrate", s.vibrate)
            .putInt("countdownSeconds", s.countdownSeconds)
            .putBoolean("autoRecord", s.autoRecord)
            .putBoolean("saveToGallery", s.saveToGallery)
            .putBoolean("keepScreenOn", s.keepScreenOn)
            .putString("screenAudio", s.screenAudio)
            .putBoolean("muteAudio", s.muteAudio)
            .putBoolean("customResolution", s.customResolution)
            .putInt("customWidth", s.customWidth)
            .putInt("customHeight", s.customHeight)
            .putInt("rotation", s.rotation)
            .putBoolean("stopRecordOnStop", s.stopRecordOnStop)
            .putBoolean("showClock", s.showClock)
            .putInt("reconnectDelaySec", s.reconnectDelaySec)
            .putBoolean("autoFocus", s.autoFocus)
            .putBoolean("stabilization", s.stabilization)
            .putBoolean("opticalStabilization", s.opticalStabilization)
            .putBoolean("showStats", s.showStats)
            .putFloat("filterLevel", s.filterLevel)
            .putString("protocol", s.protocol)
            .putInt("maxRecordings", s.maxRecordings)
            .putInt("exposure", s.exposure)
            .putInt("lowBatteryStop", s.lowBatteryStop)
            .putBoolean("showTimer", s.showTimer)
            .putBoolean("multiEnabled", s.multiEnabled)
            .putString("multiUrl", s.multiUrl)
            .putString("multiKey", s.multiKey)
            .putString("screenOrientation", s.screenOrientation)
            .putInt("keyframeSec", s.keyframeSec)
            .putString("videoQuality", s.videoQuality)
            .putString("streamName", s.streamName)
            .putString("aspectRatio", s.aspectRatio)
            .putString("mode", s.mode)
            .putString("focusMode", s.focusMode)
            .putBoolean("screensaverOn", s.screensaverOn)
            .putString("screensaverStyle", s.screensaverStyle)
            .putBoolean("useLiveStatusIndicator", s.useLiveStatusIndicator)
            .putBoolean("bluetoothMic", s.bluetoothMic)
            .putBoolean("useAccessibilityMic", s.useAccessibilityMic)
            .putBoolean("saveLiveVideo", s.saveLiveVideo)
            .putBoolean("chromaKey", s.chromaKey)
            .apply()
    }
}
