package com.fadhakkir.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.fadhakkir.app.data.UserSettings
import java.time.LocalDate

object DhikrAlarmScheduler {
    const val REQ_GENERAL = 1001
    const val REQ_CUSTOM = 2002

    fun canScheduleExact(context: Context): Boolean {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun syncAllFromSettings(context: Context, settings: UserSettings) {
        if (settings.generalReminderEnabled) {
            // يدعم الآن بدءًا من دقيقة واحدة (1 دقيقة) باستخدام AlarmManager الدقيق
            val intervalMs = settings.generalIntervalMinutes.coerceAtLeast(1) * 60_000L
            scheduleExact(
                context = context,
                requestCode = REQ_GENERAL,
                triggerAtMillis = System.currentTimeMillis() + intervalMs,
                isCustom = false,
                customText = "",
                intervalMillis = intervalMs,
                singleDayIso = "",
                dhikrIndex = 0
            )
        } else {
            cancel(context, REQ_GENERAL)
        }

        val todayIso = LocalDate.now().toString()
        val isSingleDayAllowed = settings.singleDayOnlyDateIso.isBlank() ||
            settings.singleDayOnlyDateIso == todayIso

        if (settings.customReminderEnabled && settings.customDhikrText.isNotBlank() && isSingleDayAllowed) {
            val intervalMs = settings.customIntervalMinutes.coerceAtLeast(1) * 60_000L
            scheduleExact(
                context = context,
                requestCode = REQ_CUSTOM,
                triggerAtMillis = System.currentTimeMillis() + intervalMs,
                isCustom = true,
                customText = settings.customDhikrText,
                intervalMillis = intervalMs,
                singleDayIso = settings.singleDayOnlyDateIso,
                dhikrIndex = 0
            )
        } else {
            cancel(context, REQ_CUSTOM)
        }
    }

    fun sendTestNotificationNow(
        context: Context,
        isCustom: Boolean,
        customText: String = ""
    ) {
        NotificationChannels.createAll(context)
        val title = if (isCustom) "تجربة ذِكرك المخصص — فَذَكِّر" else "تجربة التذكير الدوري — فَذَكِّر"
        val body = if (isCustom && customText.isNotBlank()) {
            customText
        } else {
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ"
        }
        DhikrAlarmReceiver.deliverNotification(
            context = context,
            notificationId = if (isCustom) 9002 else 9001,
            isCustom = isCustom,
            title = title,
            body = body
        )
    }

    fun scheduleExact(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        isCustom: Boolean,
        customText: String,
        intervalMillis: Long,
        singleDayIso: String,
        dhikrIndex: Int
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, DhikrAlarmReceiver::class.java).apply {
            putExtra(DhikrAlarmReceiver.EXTRA_IS_CUSTOM, isCustom)
            putExtra(DhikrAlarmReceiver.EXTRA_CUSTOM_TEXT, customText)
            putExtra(DhikrAlarmReceiver.EXTRA_INTERVAL_MS, intervalMillis)
            putExtra(DhikrAlarmReceiver.EXTRA_REQUEST_CODE, requestCode)
            putExtra(DhikrAlarmReceiver.EXTRA_SINGLE_DAY_ISO, singleDayIso)
            putExtra(DhikrAlarmReceiver.EXTRA_DHIKR_INDEX, dhikrIndex)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (canScheduleExact(context)) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, DhikrAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
