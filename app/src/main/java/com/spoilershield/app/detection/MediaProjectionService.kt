package com.spoilershield.app.detection

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class MediaProjectionService : Service() {

    companion object {
        const val ACTION_START = "com.spoilershield.app.START_CAPTURE"
        const val ACTION_STOP = "com.spoilershield.app.STOP_CAPTURE"

        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"

        private const val CHANNEL_ID = "spoiler_capture_channel"
        private const val NOTIFICATION_ID = 1001
        private const val TAG = "SpoilerShieldCapture"
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var hasReceivedFrame = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_START -> startCapture(intent)
            ACTION_STOP -> stopCapture()
        }

        return START_NOT_STICKY
    }

    private fun startCapture(intent: Intent) {
        if (mediaProjection != null) {
            Log.w(TAG, "Ya existe una sesión de captura.")
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(
                NOTIFICATION_ID,
                createNotification()
            )
        }

        val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)

        val resultData = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(
                EXTRA_RESULT_DATA,
                Intent::class.java
            )
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_RESULT_DATA)
        }

        if (resultData == null) {
            Log.e(TAG, "No se recibió la autorización de pantalla.")
            stopCapture()
            return
        }

        try {
            val manager = getSystemService(
                Context.MEDIA_PROJECTION_SERVICE
            ) as MediaProjectionManager

            val projection = manager.getMediaProjection(
                resultCode,
                resultData
            )

            if (projection == null) {
                Log.e(TAG, "No se pudo obtener MediaProjection.")
                stopCapture()
                return
            }

            mediaProjection = projection

            projection.registerCallback(
                object : MediaProjection.Callback() {
                    override fun onStop() {
                        Log.i(TAG, "La captura fue detenida por Android.")
                        releaseCaptureResources(stopProjection = false)
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                },
                Handler(Looper.getMainLooper())
            )

            createScreenCapture(projection)

        } catch (exception: Exception) {
            Log.e(TAG, "Error al iniciar la captura.", exception)
            stopCapture()
        }
    }

    private fun createScreenCapture(projection: MediaProjection) {
        val windowManager = getSystemService(
            Context.WINDOW_SERVICE
        ) as WindowManager

        val width: Int
        val height: Int
        val densityDpi: Int

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            width = bounds.width()
            height = bounds.height()
            densityDpi = resources.displayMetrics.densityDpi
        } else {
            @Suppress("DEPRECATION")
            val metrics = DisplayMetrics()

            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)

            width = metrics.widthPixels
            height = metrics.heightPixels
            densityDpi = metrics.densityDpi
        }

        Log.i(TAG, "Resolución de captura: ${width}x${height}")

        val reader = ImageReader.newInstance(
            width,
            height,
            PixelFormat.RGBA_8888,
            2
        )

        imageReader = reader

        reader.setOnImageAvailableListener(
            { imageReader ->
                val image = imageReader.acquireLatestImage()

                if (image != null) {
                    try {
                        if (!hasReceivedFrame) {
                            hasReceivedFrame = true

                            Log.i(
                                TAG,
                                "¡Primera imagen recibida! " +
                                        "Tamaño: ${image.width}x${image.height}"
                            )
                        }
                    } finally {
                        image.close()
                    }
                }
            },
            Handler(Looper.getMainLooper())
        )

        virtualDisplay = projection.createVirtualDisplay(
            "SpoilerShieldDisplay",
            width,
            height,
            densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            Handler(Looper.getMainLooper())
        )

        if (virtualDisplay == null) {
            throw IllegalStateException(
                "No se pudo crear VirtualDisplay."
            )
        }

        Log.i(TAG, "VirtualDisplay creado correctamente.")
    }

    private fun stopCapture() {
        Log.i(TAG, "Deteniendo captura...")
        releaseCaptureResources()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseCaptureResources(
        stopProjection: Boolean = true
    ) {
        val projection = mediaProjection
        mediaProjection = null

        virtualDisplay?.release()
        virtualDisplay = null

        imageReader?.setOnImageAvailableListener(null, null)
        imageReader?.close()
        imageReader = null

        hasReceivedFrame = false

        if (stopProjection) {
            projection?.stop()
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SpoilerShield")
            .setContentText("Protección de pantalla activa")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Captura de pantalla",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        releaseCaptureResources()
        super.onDestroy()
    }
}