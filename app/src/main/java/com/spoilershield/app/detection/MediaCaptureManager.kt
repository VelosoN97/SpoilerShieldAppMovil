package com.spoilershield.app.detection

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import androidx.core.content.ContextCompat

class MediaCaptureManager(
    private val context: Context
) {

    private val projectionManager =
        context.getSystemService(
            Context.MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

    // 1. Solicitar autorización de captura
    fun createCaptureIntent(): Intent {
        return projectionManager.createScreenCaptureIntent()
    }

    // 2. Iniciar el servicio con la autorización recibida
    fun startCapture(
        resultCode: Int,
        resultData: Intent
    ) {

        val serviceIntent = Intent(
            context,
            MediaProjectionService::class.java
        ).apply {

            action = MediaProjectionService.ACTION_START

            putExtra(
                MediaProjectionService.EXTRA_RESULT_CODE,
                resultCode
            )

            putExtra(
                MediaProjectionService.EXTRA_RESULT_DATA,
                resultData
            )
        }

        ContextCompat.startForegroundService(
            context,
            serviceIntent
        )
    }

    // 3. Detener la captura
    fun stopCapture() {

        val serviceIntent = Intent(
            context,
            MediaProjectionService::class.java
        ).apply {

            action = MediaProjectionService.ACTION_STOP
        }

        context.startService(serviceIntent)
    }
}