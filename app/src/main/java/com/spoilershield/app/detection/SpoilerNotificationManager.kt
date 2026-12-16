package com.spoilershield.app.detection

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class SpoilerNotificationManager(
    private val context: Context
) {
    companion object {
        private const val CHANNEL_ID = "spoiler_alert_channel"
        private const val CHANNEL_NAME = "Alertas de spoilers"
        private const val TAG = "SpoilerNotification"
        private const val NOTIFICATION_ID = 2001
    }

    private val notificationManager =
        NotificationManagerCompat.from(context)

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Notificaciones cuando se detectan títulos protegidos."
            }
            val manager = context.getSystemService(
                NotificationManager::class.java
            )
            manager.createNotificationChannel(channel)
        }
    }
    fun showPossibleSpoiler(
        title: String,
        mediaType: String
    ) {
        // Comprobar permiso en Android 13 o superior.
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(
                TAG,
                "No se puede mostrar la alerta: permiso denegado."
            )
            return
        }
        val contentType = if (mediaType == "MOVIE") {
            "película"
        } else {
            "serie"
        }
        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("¡Posible spoiler detectado!")
            .setContentText(
                "Se encontró una mención de $title."
            )
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        "SpoilerShield encontró una mención de la $contentType " +
                                "\"$title\" en el contenido que estás visualizando."
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()

        try {
            notificationManager.notify(
                NOTIFICATION_ID,
                notification
            )
            Log.i(
                TAG,
                "Notificación enviada para: $title"
            )
        } catch (exception: SecurityException) {
            Log.e(
                TAG,
                "No se pudo enviar la notificación.",
                exception
            )
        }
    }
}