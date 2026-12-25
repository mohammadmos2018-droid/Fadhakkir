package com.fadhakkir.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.fadhakkir.app.MainActivity
import com.fadhakkir.app.R

class FadhakkirNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_DHIKR = "fadhakkir_periodic_dhikr_v1"
        const val CHANNEL_MORNING_EVENING = "fadhakkir_morning_evening_v1"
        const val CHANNEL_SPECIAL_DAYS = "fadhakkir_special_days_v1"

        private val DHIKR_VIBRATION = longArrayOf(0, 140, 100, 140, 100, 280)
        private val SPECIAL_VIBRATION = longArrayOf(0, 250, 120, 250, 120, 450)
    }

    private val manager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val dhikrSound = Uri.parse("android.resource://${context.packageName}/${R.raw.fadhakkir_chime}")
        val specialSound = Uri.parse("android.resource://${context.packageName}/${R.raw.fadhakkir_special_day}")

        val periodicChannel = NotificationChannel(
            CHANNEL_DHIKR,
            "أذكار فَذَكِّر الدورية",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيهات دورية لذكر الله بصوت واهتزاز مميز"
            setSound(dhikrSound, audioAttrs)
            enableVibration(true)
            vibrationPattern = DHIKR_VIBRATION
            enableLights(true)
            lightColor = 0xFF1E5643.toInt()
        }

        val morningEveningChannel = NotificationChannel(
            CHANNEL_MORNING_EVENING,
            "أذكار الصباح والمساء",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تذكير بأذكار الصباح والمساء الصحيحة"
            setSound(dhikrSound, audioAttrs)
            enableVibration(true)
            vibrationPattern = DHIKR_VIBRATION
        }

        val specialDayChannel = NotificationChannel(
            CHANNEL_SPECIAL_DAYS,
            "مناسبات إيمانية (الجمعة وعرفة)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "الصلاة على النبي ﷺ يوم الجمعة وذكر يوم عرفة"
            setSound(specialSound, audioAttrs)
            enableVibration(true)
            vibrationPattern = SPECIAL_VIBRATION
        }

        manager.createNotificationChannels(
            listOf(periodicChannel, morningEveningChannel, specialDayChannel)
        )
    }

    fun showDhikrNotification(
        notificationId: Int,
        channelId: String,
        title: String,
        dhikrText: String,
        reference: String? = null
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullBody = if (reference.isNullOrBlank()) dhikrText else "$dhikrText\n\n[$reference]"

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_fadhakkir_notif)
            .setContentTitle(title)
            .setContentText(dhikrText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(notificationId, notification)
    }
}
