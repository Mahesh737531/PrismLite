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
import android.os.Build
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

        var listener: ((String, Boolean) -> Unit)? = null
    }

    private var genericStream: GenericStream? = null
    private var mediaProjection: MediaProjection? = null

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
                    rotation = intent.getIntExtra(EXTRA_ROTATION, 0)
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
        rotation: Int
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
            val videoOk = stream.prepareVideo(
                width = width, height = height, bitrate = bitrate, fps = fps,
                iFrameInterval = 2, rotation = rotation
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

    private fun stopCast() {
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
