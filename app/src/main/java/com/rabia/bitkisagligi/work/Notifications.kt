package com.rabia.bitkisagligi.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rabia.bitkisagligi.MainActivity
import com.rabia.bitkisagligi.data.Plant

object Notifications {

    private const val CHANNEL_ID = "sulama_uyarilari"
    private const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Sulama ve sağlık uyarıları",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Sulama süresi aşılan bitkiler için uyarı" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun showWateringReminder(context: Context, plants: List<Plant>) {
        // Android 13+ izin verilmediyse bildirim gösterilmez
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val title = if (plants.size == 1) "${plants[0].name} sulanmayı bekliyor 💧"
        else "${plants.size} bitkinin sulama zamanı geçti 💧"
        val text = plants.joinToString(", ") { it.name }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
