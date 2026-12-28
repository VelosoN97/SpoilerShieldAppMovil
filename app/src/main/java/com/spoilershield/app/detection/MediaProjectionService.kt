
package com.spoilershield.app.detection

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.WindowManager
import com.spoilershield.app.database.DatabaseProvider
import com.spoilershield.app.repository.ProtectedMediaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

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

    private lateinit var textRecognitionManager: TextRecognitionManager
    private lateinit var spoilerNotificationManager: SpoilerNotificationManager

    private lateinit var captureThread: HandlerThread
    private lateinit var captureHandler: Handler

    private val isProcessingFrame = AtomicBoolean(false)

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val protectedTitles = AtomicReference<List<SpoilerMatch>>(
        emptyList()
    )

    private val lastLoggedMatches = AtomicReference<Set<String>>(
        emptySet()
    )

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()

        textRecognitionManager = TextRecognitionManager()

        spoilerNotificationManager = SpoilerNotificationManager(
            applicationContext
        )

        captureThread = HandlerThread(
            "SpoilerShieldCaptureThread"
        ).apply {
            start()
        }

        captureHandler = Handler(captureThread.looper)

        observeProtectedMedia()
    }

    private fun observeProtectedMedia() {

        serviceScope.launch {
            try {
                val database = DatabaseProvider.getDatabase(
                    applicationContext
                )

                val repository = ProtectedMediaRepository(
                    database.protectedMediaDao()
                )

                repository.getActiveMedia().collect { mediaList ->

                    val updatedTitles = mediaList.map { media ->

                        val alternativeTitles = try {

                            if (media.alternativeTitles.isNullOrBlank()) {
                                emptyList()
                            } else {

                                val type = object : TypeToken<List<String>>() {}.type

                                Gson().fromJson<List<String>>(
                                    media.alternativeTitles,
                                    type
                                ) ?: emptyList()
                            }

                        } catch (exception: Exception) {

                            Log.e(
                                TAG,
                                "Error leyendo títulos alternativos de ${media.title}",
                                exception
                            )

                            emptyList()
                        }

                        SpoilerMatch(
                            title = media.title,
                            mediaType = media.mediaType,
                            originalTitle = media.originalTitle,
                            alternativeTitles = alternativeTitles
                        )
                    }

                    protectedTitles.set(updatedTitles)

                    Log.i(
                        TAG,
                        "Contenidos protegidos actualizados: ${updatedTitles.size}"
                    )

                    updatedTitles.forEach { media ->

                        Log.d(
                            TAG,
                            "Protegido: ${media.title} | Original: ${media.originalTitle} | Alternativos: ${media.alternativeTitles}"
                        )
                    }
                }

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Error observando contenidos protegidos.",
                    exception
                )
            }
        }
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

        val resultCode = intent.getIntExtra(
            EXTRA_RESULT_CODE,
            0
        )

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
                        Log.i(
                            TAG,
                            "La captura fue detenida por Android."
                        )

                        releaseCaptureResources(
                            stopProjection = false
                        )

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

    private fun createScreenCapture(
        projection: MediaProjection
    ) {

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
            { source ->

                val image = source.acquireLatestImage()
                    ?: return@setOnImageAvailableListener

                if (!isProcessingFrame.compareAndSet(false, true)) {
                    image.close()
                    return@setOnImageAvailableListener
                }

                val bitmap = try {
                    imageToBitmap(image)
                } catch (exception: Exception) {
                    Log.e(TAG, "Error convirtiendo la imagen.", exception)
                    null
                } finally {
                    image.close()
                }

                if (bitmap == null) {
                    isProcessingFrame.set(false)
                    return@setOnImageAvailableListener
                }

                if (!hasReceivedFrame) {
                    hasReceivedFrame = true

                    Log.i(
                        TAG,
                        "Primera imagen recibida: ${bitmap.width}x${bitmap.height}"
                    )
                }

                textRecognitionManager.recognizeText(
                    bitmap = bitmap,

                    onSuccess = { detectedBlocks ->

                        if (detectedBlocks.isNotEmpty()) {

                            Log.i(
                                TAG,
                                "BLOQUES OCR DETECTADOS: ${detectedBlocks.size}"
                            )

                            detectedBlocks.forEachIndexed { index, block ->

                                Log.d(
                                    TAG,
                                    "BLOQUE ${index + 1}: $block"
                                )
                            }

                            val currentProtectedTitles =
                                protectedTitles.get()

                            val matches = SpoilerDetector.detect(
                                recognizedBlocks = detectedBlocks,
                                protectedTitles = currentProtectedTitles
                            )

                            val currentMatches = matches
                                .map {
                                    "${it.mediaType}:${it.title}"
                                }
                                .toSet()

                            if (currentMatches.isNotEmpty()) {

                                if (lastLoggedMatches.getAndSet(
                                        currentMatches
                                    ) != currentMatches
                                ) {

                                    matches.forEach { match ->

                                        Log.w(
                                            TAG,
                                            "POSIBLE SPOILER DETECTADO: ${match.title} (${match.mediaType})"
                                        )

                                        spoilerNotificationManager.showPossibleSpoiler(
                                            title = match.title,
                                            mediaType = match.mediaType
                                        )
                                    }
                                }

                            } else {
                                lastLoggedMatches.set(emptySet())
                            }

                        } else {

                            Log.i(
                                TAG,
                                "No se detectaron bloques de texto en esta imagen."
                            )

                            lastLoggedMatches.set(emptySet())
                        }

                        bitmap.recycle()
                        isProcessingFrame.set(false)
                    },

                    onError = { exception ->

                        Log.e(
                            TAG,
                            "Error durante el reconocimiento OCR.",
                            exception
                        )

                        bitmap.recycle()
                        isProcessingFrame.set(false)
                    }
                )
            },
            captureHandler
        )

        virtualDisplay = projection.createVirtualDisplay(
            "SpoilerShieldDisplay",
            width,
            height,
            densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            captureHandler
        )

        if (virtualDisplay == null) {
            throw IllegalStateException(
                "No se pudo crear VirtualDisplay."
            )
        }

        Log.i(TAG, "VirtualDisplay creado correctamente.")
    }

    private fun imageToBitmap(image: Image): Bitmap {

        val plane = image.planes[0]
        val buffer = plane.buffer

        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride

        val rowPadding = rowStride - (pixelStride * image.width)

        val paddedWidth = image.width + (rowPadding / pixelStride)

        val paddedBitmap = Bitmap.createBitmap(
            paddedWidth,
            image.height,
            Bitmap.Config.ARGB_8888
        )

        buffer.rewind()
        paddedBitmap.copyPixelsFromBuffer(buffer)

        val croppedBitmap = Bitmap.createBitmap(
            paddedBitmap,
            0,
            0,
            image.width,
            image.height
        )

        paddedBitmap.recycle()

        return croppedBitmap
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

        imageReader?.setOnImageAvailableListener(null, null)
        imageReader?.close()
        imageReader = null

        virtualDisplay?.release()
        virtualDisplay = null

        hasReceivedFrame = false
        isProcessingFrame.set(false)
        lastLoggedMatches.set(emptySet())

        if (stopProjection) {
            projection?.stop()
        }
    }

    private fun createNotification(): Notification {

        return Notification.Builder(this, CHANNEL_ID)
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

        serviceScope.cancel()

        if (::textRecognitionManager.isInitialized) {
            textRecognitionManager.close()
        }

        if (::captureThread.isInitialized) {
            captureThread.quitSafely()
        }

        super.onDestroy()
    }
}
