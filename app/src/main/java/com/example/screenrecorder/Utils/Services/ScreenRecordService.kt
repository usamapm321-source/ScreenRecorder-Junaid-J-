package com.example.screenrecorder.Utils.Services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.screenrecorder.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class VideoResolution(val width: Int, val height: Int, val displayName: String) {
    P240(426, 240, "240p"), P360(640, 360, "360p"), P480(854, 480, "480p"), P720(
        1280, 720, "720p"
    ),
    P1080(1920, 1080, "1080p");

    companion object {
        fun fromHeight(height: Int): VideoResolution {
            return when (height) {
                240 -> P240
                360 -> P360
                480 -> P480
                720 -> P720
                1080 -> P1080
                else -> P720
            }
        }
    }
}

class ScreenRecordService : Service() {
    private var mediaProjection: MediaProjection? = null
    private var mediaRecorder: MediaRecorder? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var isRecording = false

    // Floating overlay
    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var timerTextView: TextView? = null
    private var isMenuOpen = false

    // Timer
    private var startTime: Long = 0
    private var timerJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    companion object {
        private const val TAG = "ScreenRecordService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "screen_record_channel"
        private const val CHANNEL_NAME = "Screen Recording"
        const val EXTRA_RESULT_CODE = "resultCode"
        const val EXTRA_DATA = "data"
        const val EXTRA_RESOLUTION = "resolution"
        const val ACTION_STOP = "ACTION_STOP_RECORDING"
    }

    private val mediaProjectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            Log.d(TAG, "MediaProjection stopped via callback")
            stopRecording()
        }

        override fun onCapturedContentResize(width: Int, height: Int) {
            Log.d(TAG, "Captured content resized: ${width}x${height}")
        }

        override fun onCapturedContentVisibilityChanged(isVisible: Boolean) {
            Log.d(TAG, "Captured content visibility changed: $isVisible")
        }
    }

    override fun onBind(p0: Intent?): IBinder? {
        Log.d(TAG, "onBind called")
        return null
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate called")
        Log.d(TAG, "Android SDK version: ${Build.VERSION.SDK_INT}")
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand called with action: ${intent?.action}")

        when (intent?.action) {
            ACTION_STOP -> {
                Log.d(TAG, "Stop action received")
                stopRecording()
                return START_NOT_STICKY
            }
        }

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>(EXTRA_DATA)
        val resolutionHeight = intent?.getIntExtra(EXTRA_RESOLUTION, 720) ?: 720
        val resolution = VideoResolution.fromHeight(resolutionHeight)

        Log.d(TAG, "Result code: $resultCode")
        Log.d(TAG, "Data intent: ${data != null}")
        Log.d(TAG, "Resolution: ${resolution.displayName}")

        if (resultCode == 0) {
            Log.e(TAG, "Invalid result code received!")
            stopSelf()
            return START_NOT_STICKY
        }

        if (data == null) {
            Log.e(TAG, "Data intent is null!")
            stopSelf()
            return START_NOT_STICKY
        }

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        Log.d(TAG, "Foreground service started with notification")

        try {
            setupMediaRecorder(resolution)
            startRecording(resultCode, data, resolution)

            // Show floating timer if overlay permission granted
            if (canDrawOverlays()) {
                showFloatingTimer()
            } else {
                Log.w(TAG, "Overlay permission not granted, skipping floating timer")
            }

            Log.d(TAG, "Recording started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting recording: ${e.message}", e)
            stopSelf()
        }

        return START_STICKY
    }

    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.provider.Settings.canDrawOverlays(this)
        } else {
            true
        }
    }

    private fun showFloatingTimer() {
        Log.d(TAG, "Showing floating timer overlay")

        try {
            val inflater = LayoutInflater.from(this)
            floatingView = inflater.inflate(R.layout.floating_timer_layout, null)

            val params = WindowManager.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.END
            }

            windowManager?.addView(floatingView, params)
            Log.d(TAG, "Floating view added to window")

            setupFabMenu(floatingView!!)
            startTimer()

            val fabMain = floatingView!!.findViewById<View>(R.id.fabMain)
            makeViewDraggable(fabMain, params)

        } catch (e: Exception) {
            Log.e(TAG, "Error showing floating timer: ${e.message}", e)
        }
    }

    private fun setupFabMenu(floatingView: View) {
        val fabMain = floatingView.findViewById<FrameLayout>(R.id.fabMain)
        val fabStop = floatingView.findViewById<FrameLayout>(R.id.fabStop)
        val fabPause = floatingView.findViewById<FrameLayout>(R.id.fabPause)
        val fabClose = floatingView.findViewById<FrameLayout>(R.id.fabClose)
        timerTextView = floatingView.findViewById(R.id.timerText)

        // Disable touch interception for main FAB to allow dragging
        fabMain.setOnClickListener {
            Log.d(TAG, "Main FAB clicked, menu open: $isMenuOpen")
            if (isMenuOpen) {
                closeMenu(fabStop, fabPause, fabClose)
            } else {
                openMenu(fabStop, fabPause, fabClose)
            }
            isMenuOpen = !isMenuOpen
        }

        fabStop.setOnClickListener {
            Log.d(TAG, "Stop button clicked")
            stopRecording()
            closeMenu(fabStop, fabPause, fabClose)
            isMenuOpen = false
        }

        fabPause.setOnClickListener {
            Log.d(TAG, "Pause button clicked")
            // TODO: Implement pause functionality
            closeMenu(fabStop, fabPause, fabClose)
            isMenuOpen = false
        }

        fabClose.setOnClickListener {
            Log.d(TAG, "Close button clicked")
            hideFloatingTimer()
            closeMenu(fabStop, fabPause, fabClose)
            isMenuOpen = false
        }
    }

    private fun openMenu(vararg views: View) {
        Log.d(TAG, "Opening menu")
        views.forEachIndexed { index, view ->
            view.visibility = View.VISIBLE
            view.alpha = 1f
            view.isClickable = true
        }
    }

    private fun closeMenu(vararg views: View) {
        Log.d(TAG, "Closing menu")
        views.forEach { view ->
            view.visibility = View.INVISIBLE
            view.alpha = 0f
            view.isClickable = false
        }
    }

    private fun makeViewDraggable(dragView: View, params: WindowManager.LayoutParams) {
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var dragging = false

        dragView.setOnTouchListener { v, event ->
            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    dragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - touchX
                    val dy = event.rawY - touchY

                    if (abs(dx) > 8 || abs(dy) > 8) {
                        dragging = true
                        params.x = startX + dx.toInt()
                        params.y = startY + dy.toInt()
                        windowManager?.updateViewLayout(floatingView, params)
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        v.performClick()
                    }
                    dragging = false
                    true
                }

                else -> false
            }
        }
    }


    private fun startTimer() {
        startTime = System.currentTimeMillis()
        Log.d(TAG, "Timer started at: $startTime")

        timerJob = serviceScope.launch {
            while (isActive && isRecording) {
                val elapsedMillis = System.currentTimeMillis() - startTime
                val formattedTime = formatElapsedTime(elapsedMillis)

                withContext(Dispatchers.Main) {
                    timerTextView?.text = formattedTime
                }

                delay(1000) // Update every second
            }
        }
    }

    private fun formatElapsedTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60

        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    private fun hideFloatingTimer() {
        Log.d(TAG, "Hiding floating timer")

        timerJob?.cancel()
        timerJob = null

        floatingView?.let { view ->
            try {
                windowManager?.removeView(view)
                Log.d(TAG, "Floating view removed")
            } catch (e: Exception) {
                Log.e(TAG, "Error removing floating view: ${e.message}", e)
            }
        }

        floatingView = null
        timerTextView = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Screen recording notification"
            }

            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel created")
        }
    }

    private fun createNotification(): Notification {
        val stopIntent = Intent(this, ScreenRecordService::class.java).apply {
            action = ACTION_STOP
        }

        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle("Screen Recording")
            .setContentText("Recording your screen...")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_LOW).addAction(
                android.R.drawable.ic_media_pause, "Stop", stopPendingIntent
            ).setOngoing(true).build()
    }

    private fun setupMediaRecorder(resolution: VideoResolution) {
        Log.d(TAG, "Setting up MediaRecorder with resolution: ${resolution.displayName}")

        val outputFile = File(
            getExternalFilesDir(null),
            "screen_${resolution.displayName}_${System.currentTimeMillis()}.mp4"
        )

        Log.d(TAG, "Output file path: ${outputFile.absolutePath}")

        try {
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION") MediaRecorder()
            }.apply {
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                Log.d(TAG, "Video source set")

                setAudioSource(MediaRecorder.AudioSource.MIC)
                Log.d(TAG, "Audio source set")

                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                Log.d(TAG, "Output format set")

                setOutputFile(outputFile.absolutePath)
                Log.d(TAG, "Output file set")

                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                Log.d(TAG, "Video encoder set")

                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                Log.d(TAG, "Audio encoder set")

                setVideoSize(resolution.width, resolution.height)
                Log.d(TAG, "Video size set: ${resolution.width}x${resolution.height}")

                setVideoFrameRate(30)
                Log.d(TAG, "Frame rate set: 30fps")

                val bitrate = when (resolution) {
                    VideoResolution.P240 -> 1 * 1024 * 1024
                    VideoResolution.P360 -> 2 * 1024 * 1024
                    VideoResolution.P480 -> 3 * 1024 * 1024
                    VideoResolution.P720 -> 5 * 1024 * 1024
                    VideoResolution.P1080 -> 8 * 1024 * 1024
                }
                setVideoEncodingBitRate(bitrate)
                Log.d(TAG, "Bitrate set: ${bitrate / (1024 * 1024)}MB/s")

                prepare()
                Log.d(TAG, "MediaRecorder prepared successfully")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up MediaRecorder: ${e.message}", e)
            throw e
        }
    }

    private fun startRecording(resultCode: Int, data: Intent, resolution: VideoResolution) {
        Log.d(TAG, "Starting recording...")

        try {
            val mediaProjectionManager =
                getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            Log.d(TAG, "MediaProjectionManager obtained")

            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)
            Log.d(TAG, "MediaProjection created: ${mediaProjection != null}")

            if (mediaProjection == null) {
                Log.e(TAG, "Failed to create MediaProjection!")
                throw IllegalStateException("MediaProjection is null")
            }

            mediaProjection?.registerCallback(mediaProjectionCallback, null)
            Log.d(TAG, "MediaProjection callback registered")

            virtualDisplay = mediaProjection?.createVirtualDisplay(
                "ScreenRecording",
                resolution.width,
                resolution.height,
                resources.displayMetrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                mediaRecorder?.surface,
                null,
                null
            )
            Log.d(TAG, "VirtualDisplay created: ${virtualDisplay != null}")

            if (virtualDisplay == null) {
                Log.e(TAG, "Failed to create VirtualDisplay!")
                throw IllegalStateException("VirtualDisplay is null")
            }

            mediaRecorder?.start()
            isRecording = true
            Log.d(TAG, "MediaRecorder started successfully!")

        } catch (e: Exception) {
            Log.e(TAG, "Error in startRecording: ${e.message}", e)
            throw e
        }
    }

    private fun stopRecording() {
        Log.d(TAG, "Stopping recording...")

        if (!isRecording) {
            Log.d(TAG, "Not currently recording, skipping stop")
            hideFloatingTimer()
            stopSelf()
            return
        }

        try {
            mediaRecorder?.apply {
                stop()
                Log.d(TAG, "MediaRecorder stopped")
                reset()
                Log.d(TAG, "MediaRecorder reset")
                release()
                Log.d(TAG, "MediaRecorder released")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping MediaRecorder: ${e.message}", e)
        }

        virtualDisplay?.release()
        Log.d(TAG, "VirtualDisplay released")

        mediaProjection?.unregisterCallback(mediaProjectionCallback)
        Log.d(TAG, "MediaProjection callback unregistered")

        mediaProjection?.stop()
        Log.d(TAG, "MediaProjection stopped")

        hideFloatingTimer()

        mediaRecorder = null
        virtualDisplay = null
        mediaProjection = null
        isRecording = false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION") stopForeground(true)
        }
        stopSelf()
        Log.d(TAG, "Service stopped")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy called")
        serviceScope.cancel()
        if (isRecording) {
            stopRecording()
        }
    }
}