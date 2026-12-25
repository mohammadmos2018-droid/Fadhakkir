package com.fadhakkir.app.alarm

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.fadhakkir.app.MainActivity
import com.fadhakkir.app.R
import com.fadhakkir.app.data.AdhkarRepository
import com.fadhakkir.app.data.AppPreferences
import com.fadhakkir.app.domain.HijriCalendarManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class DhikrAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_IS_CUSTOM = "extra_is_custom"
        const val EXTRA_CUSTOM_TEXT = "extra_custom_text"
        const val EXTRA_INTERVAL_MS = "extra_interval_ms"
        const val EXTRA_REQUEST_CODE = "extra_request_code"
        const val EXTRA_SINGLE_DAY_ISO = "extra_single_day_iso"
        const val EXTRA_DHIKR_INDEX = "extra_dhikr_index"

        fun deliverNotification(
            context: Context,
            notificationId: Int,
            isCustom: Boolean,
            title: String,
            body: String
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val channelId = if (isCustom) {
                NotificationChannels.CUSTOM_CHANNEL_ID
            } else {
                NotificationChannels.GENERAL_CHANNEL_ID
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification_dhikr)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOnlyAlertOnce(false)
                .setContentIntent(contentPendingIntent)
                .setAutoCancel(true)
                .build()

            context.getSystemService(NotificationManager::class.java)
                .notify(notificationId, notification)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val isCustom = intent.getBooleanExtra(EXTRA_IS_CUSTOM, false)
        val customText = intent.getStringExtra(EXTRA_CUSTOM_TEXT).orEmpty()
        val intervalMs = intent.getLongExtra(EXTRA_INTERVAL_MS, 30 * 60_000L).coerceAtLeast(60_000L)
        val reqCode = intent.getIntExtra(EXTRA_REQUEST_CODE, DhikrAlarmScheduler.REQ_GENERAL)
        val singleDayIso = intent.getStringExtra(EXTRA_SINGLE_DAY_ISO).orEmpty()
        val dhikrIndex = intent.getIntExtra(EXTRA_DHIKR_INDEX, 0)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                NotificationChannels.createAll(context)
                val settings = AppPreferences(context).getSnapshot()
                val todayIso = LocalDate.now().toString()

                if (isCustom && singleDayIso.isNotBlank() && singleDayIso != todayIso) {
                    return@launch
                }

                if (!isCustom && settings.customReminderEnabled &&
                    settings.singleDayOnlyDateIso == todayIso &&
                    settings.customDhikrText.isNotBlank()
                ) {
                    DhikrAlarmScheduler.scheduleExact(
                        context, reqCode, System.currentTimeMillis() + intervalMs,
                        false, "", intervalMs, "", dhikrIndex
                    )
                    return@launch
                }

                val dayInfo = HijriCalendarManager.getTodayInfo(settings.hijriOffset)

                val (title, body) = if (isCustom) {
                    "ذِكرك المخصص — فَذَكِّر" to customText
                } else if (dayInfo.isArafah && dayInfo.specialDhikr != null) {
                    "يوم عرفة — فَذَكِّر" to dayInfo.specialDhikr
                } else if (dayInfo.isFriday && dayInfo.specialDhikr != null && dhikrIndex % 2 == 0) {
                    "يوم الجمعة — فَذَكِّر" to dayInfo.specialDhikr
                } else {
                    val list = AdhkarRepository.periodicAdhkar
                    "فَذَكِّر" to list[dhikrIndex % list.size]
                }

                deliverNotification(context, reqCode, isCustom, title, body)

                DhikrAlarmScheduler.scheduleExact(
                    context = context,
                    requestCode = reqCode,
                    triggerAtMillis = System.currentTimeMillis() + intervalMs,
                    isCustom = isCustom,
                    customText = customText,
                    intervalMillis = intervalMs,
                    singleDayIso = singleDayIso,
                    dhikrIndex = (dhikrIndex + 1) % 1000
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
