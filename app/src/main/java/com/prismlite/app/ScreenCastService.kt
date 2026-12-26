package com.prismlite.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.pedro.common.AudioCodec
import com.pedro.common.ConnectChecker
import com.pedro.common.VideoCodec
import com.pedro.encoder.input.sources.audio.InternalAudioSource
import com.pedro.encoder.input.sources.audio.MicrophoneSource
import com.pedro.encoder.input.sources.audio.MixAudioSource
import com.pedro.encoder.input.sources.video.NoVideoSource
import com.pedro.encoder.input.sources.video.ScreenSource
import com.pedro.library.generic.GenericStream

class ScreenCastService : Service(), ConnectChecker {

    companion object {
        const val CHANNEL_ID = "prismlite_screen"
        const val NOTIFY_ID = 4201
        const val ACTION_START = "com.prismlite.app.action.SCREEN_START"
        const val ACTION_STOP = "com.prismlite.app.action.SCREEN_STOP"
        const val EXTRA_RESULT_CODE = "resultCode"
        const val EXTRA_DATA = "data"
        const val EXTRA_URL = "url"
        const val EXTRA_WIDTH = "width"
        const val EXTRA_HEIGHT = "height"
        const val EXTRA_FPS = "fps"
        const val EXTRA_BITRATE = "bitrate"
        const val EXTRA_CODEC = "codec"
        const val EXTRA_SCREEN_AUDIO = "screenAudio"
        const val EXTRA_ROTATION = "rotation"
        const val EXTRA_RESOLUTION = "resolution"

        var listener: ((String, Boolean) -> Unit)? = null
        var isCasting: Boolean = false
        var lastStatus: String = ""
        var lastStreaming: Boolean = false
    }

    private var genericStream: GenericStream? = null
    private var mediaProjection: MediaProjection? = null
    private var currentUrl: String = ""
    private var bitrateBps: Int = 4000000
    private var fpsValue: Int = 30
    private var resolutionName: String = "1080p"
    private var isLandscape: Boolean? = null
    private var displayListener: DisplayManager.DisplayListener? = null
    private var overlayView: android.view.View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopCast()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                createChannel()
                startForegroundCompat()
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
                val data: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_DATA)
                }
                startCast(
                    resultCode = resultCode,
                    data = data,
                    url = intent.getStringExtra(EXTRA_URL) ?: "",
                    width = intent.getIntExtra(EXTRA_WIDTH, 1280),
                    height = intent.getIntExtra(EXTRA_HEIGHT, 720),
                    fps = intent.getIntExtra(EXTRA_FPS, 30),
                    bitrate = intent.getIntExtra(EXTRA_BITRATE, 4000000),
                    codec = intent.getStringExtra(EXTRA_CODEC) ?: "H264",
                    screenAudio = intent.getStringExtra(EXTRA_SCREEN_AUDIO) ?: "mic",
                    rotation = intent.getIntExtra(EXTRA_ROTATION, 0),
                    resolution = intent.getStringExtra(EXTRA_RESOLUTION) ?: "1080p"
                )
            }
        }
        return START_NOT_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Screen cast", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun buildNotification(text: String) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_camera)
        .setContentTitle("PrismLite screen cast")
        .setContentText(text)
        .setOngoing(true)
        .addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            "Stop",
            PendingIntent.getService(
                this, 1,
                Intent(this, ScreenCastService::class.java).apply { action = ACTION_STOP },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    private fun startForegroundCompat() {
        val notification = buildNotification("Starting screen cast")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFY_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIFY_ID, notification)
        }
    }

    private fun startCast(
        resultCode: Int,
        data: Intent?,
        url: String,
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        codec: String,
        screenAudio: String,
        rotation: Int,
        resolution: String
    ) {
        try {
            if (data == null) {
                notifyStatus("Screen capture denied", false)
                stopSelf()
                return
            }
            val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val projection = mpm.getMediaProjection(resultCode, data)
            if (projection == null) {
                notifyStatus("Screen capture denied", false)
                stopSelf()
                return
            }
            mediaProjection = projection
            isCasting = true
            addOverlay()
            currentUrl = url
            bitrateBps = bitrate
            fpsValue = fps
            resolutionName = resolution
            registerDisplayListener()
            val stream = GenericStream(applicationContext, this, NoVideoSource(), MicrophoneSource())
            genericStream = stream
            stream.setVideoCodec(if (codec == "H265") VideoCodec.H265 else VideoCodec.H264)
            stream.setAudioCodec(AudioCodec.AAC)
            runCatching { stream.getGlInterface().setForceRender(true, 15) }
            stream.changeVideoSource(ScreenSource(applicationContext, projection))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && screenAudio == "internal") {
                stream.changeAudioSource(InternalAudioSource(projection))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && screenAudio == "mix") {
                stream.changeAudioSource(MixAudioSource(projection))
            } else {
                stream.changeAudioSource(MicrophoneSource())
            }
            val real = displayMetricsReal()
            val landscapeNow = real.widthPixels > real.heightPixels
            isLandscape = landscapeNow
            val shortSide = minOf(real.widthPixels, real.heightPixels).toFloat()
            val longSide = maxOf(real.widthPixels, real.heightPixels).toFloat()
            val targetShort = when (resolution) {
                "720p" -> 720f
                "1440p" -> 1440f
                else -> 1080f
            }
            val scale = targetShort / shortSide
            val calcWidth = ((longSide * scale).toInt() / 2) * 2
            val calcHeight = ((shortSide * scale).toInt() / 2) * 2
            val calcRotation = if (landscapeNow) 0 else 90
            val videoOk = stream.prepareVideo(
                width = calcWidth, height = calcHeight, bitrate = bitrate, fps = fps,
                iFrameInterval = 2, rotation = calcRotation
            )
            val audioOk = stream.prepareAudio(
                sampleRate = 44100, isStereo = true, bitrate = 128 * 1024,
                echoCanceler = true, noiseSuppressor = true
            )
            if (!videoOk || !audioOk) {
                notifyStatus("Screen prepare failed", false)
                stopCast()
                stopSelf()
                return
            }
            stream.startStream(url)
            notifyStatus("Connecting…", true)
        } catch (e: Exception) {
            notifyStatus("Screen cast failed: ${e.message}", false)
            stopSelf()
        }
    }

    private fun addOverlay() {
        if (overlayView != null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) return
        runCatching {
            val wm = getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
            val tv = android.widget.TextView(this)
            tv.text = "● PRISM"
            tv.setTextColor(android.graphics.Color.WHITE)
            tv.textSize = 13f
            tv.setPadding(30, 16, 30, 16)
            tv.setBackgroundColor(android.graphics.Color.parseColor("#CCFF2E63"))
            tv.setOnClickListener {
                runCatching {
                    startActivity(
                        Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
            tv.setOnLongClickListener {
                stopCast()
                stopSelf()
                true
            }
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                @Suppress("DEPRECATION") android.view.WindowManager.LayoutParams.TYPE_PHONE
            val params = android.view.WindowManager.LayoutParams(
                android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                android.view.WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                android.graphics.PixelFormat.TRANSLUCENT
            )
            params.gravity = android.view.Gravity.TOP or android.view.Gravity.START
            params.x = 24
            params.y = 140
            wm.addView(tv, params)
            overlayView = tv
        }
    }

    private fun updateOverlay(text: String) {
        (overlayView as? android.widget.TextView)?.text = "● $text"
    }

    private fun removeOverlay() {
        runCatching {
            val wm = getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
            overlayView?.let { wm.removeView(it) }
        }
        overlayView = null
    }

    private fun displayMetricsReal(): DisplayMetrics {
        val out = DisplayMetrics()
        runCatching {
            val manager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val display = manager.getDisplay(android.view.Display.DEFAULT_DISPLAY)
            @Suppress("DEPRECATION")
            display?.getRealMetrics(out)
        }
        if (out.widthPixels <= 0 || out.heightPixels <= 0) {
            out.setTo(resources.displayMetrics)
        }
        return out
    }

    private fun registerDisplayListener() {
        isLandscape = displayMetricsReal().let { it.widthPixels > it.heightPixels }
        if (displayListener != null) return
        val manager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {}
            override fun onDisplayRemoved(displayId: Int) {}
            override fun onDisplayChanged(displayId: Int) {
                val metrics = displayMetricsReal()
                val landscapeNow = metrics.widthPixels > metrics.heightPixels
                if (isLandscape != null && isLandscape != landscapeNow) {
                    isLandscape = landscapeNow
                    restartCapture(landscapeNow, metrics)
                } else {
                    isLandscape = landscapeNow
                }
            }
        }
        displayListener = listener
        manager.registerDisplayListener(listener, Handler(Looper.getMainLooper()))
    }

    private fun restartCapture(landscape: Boolean, metrics: DisplayMetrics) {
        val stream = genericStream ?: return
        val url = currentUrl
        if (url.isEmpty()) return
        val shortSide = minOf(metrics.widthPixels, metrics.heightPixels).toFloat()
        val longSide = maxOf(metrics.widthPixels, metrics.heightPixels).toFloat()
        val targetShort = when (resolutionName) {
            "720p" -> 720f
            "1440p" -> 1440f
            else -> 1080f
        }
        val scale = targetShort / shortSide
        val width = ((longSide * scale).toInt() / 2) * 2
        val height = ((shortSide * scale).toInt() / 2) * 2
        val rotation = if (landscape) 0 else 90
        runCatching {
            if (stream.isStreaming) stream.stopStream()
            stream.prepareVideo(
                width = width, height = height, bitrate = bitrateBps, fps = fpsValue,
                iFrameInterval = 2, rotation = rotation
            )
            stream.startStream(url)
        }.onFailure { notifyStatus("Rotation restart failed: ${it.message}", false) }
        notifyStatus("Reconnecting after rotation…", true)
    }

    private fun stopCast() {
        isCasting = false
        removeOverlay()
        displayListener?.let { listener ->
            runCatching {
                (getSystemService(Context.DISPLAY_SERVICE) as DisplayManager).unregisterDisplayListener(listener)
            }
        }
        displayListener = null
        isLandscape = null
        runCatching { genericStream?.let { if (it.isStreaming) it.stopStream() } }
        runCatching { genericStream?.release() }
        genericStream = null
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        notifyStatus("Stopped", false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    private fun notifyStatus(text: String, streaming: Boolean) {
        lastStatus = text
        lastStreaming = streaming
        updateOverlay(text)
        listener?.invoke(text, streaming)
        runCatching {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIFY_ID, buildNotification(text))
        }
    }

    override fun onDestroy() {
        stopCast()
        super.onDestroy()
    }

    override fun onConnectionStarted(url: String) {
        notifyStatus("Connecting…", true)
    }

    override fun onConnectionSuccess() {
        notifyStatus("Live", true)
    }

    override fun onConnectionFailed(reason: String) {
        notifyStatus("Failed: $reason", false)
    }

    override fun onDisconnect() {
        notifyStatus("Disconnected", false)
    }

    override fun onAuthError() {
        notifyStatus("Auth error", false)
    }

    override fun onAuthSuccess() {
        notifyStatus("Auth OK", true)
    }
}
