package com.fadhakkir.app.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fadhakkir.app.FadhakkirApp
import com.fadhakkir.app.notification.FadhakkirNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class DhikrAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as FadhakkirApp
        val type = intent.getStringExtra(ReminderScheduler.EXTRA_ALARM_TYPE)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (type) {
                    ReminderScheduler.TYPE_PERIODIC -> handlePeriodicDhikr(app)
                    ReminderScheduler.TYPE_SPECIAL_DAY -> handleSpecialDay(app)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handlePeriodicDhikr(app: FadhakkirApp) {
        val settings = app.prefsRepo.getSnapshot()
        val todayEpoch = LocalDate.now().toEpochDay()

        val dhikr = if (settings.focusDhikrId != null && settings.focusDateEpochDay == todayEpoch) {
            app.database.dhikrDao().getById(settings.focusDhikrId)
        } else {
            app.database.dhikrDao().getRandomEnabledPeriodic()
        }

        if (dhikr != null) {
            app.notifier.showDhikrNotification(
                notificationId = 2001,
                channelId = FadhakkirNotificationManager.CHANNEL_DHIKR,
                title = "فَذَكِّر",
                dhikrText = dhikr.arabicText,
                reference = dhikr.source
            )
        }

        if (settings.remindersEnabled) {
            app.scheduler.scheduleNextPeriodicDhikr(settings.intervalMinutes)
        }
    }

    private suspend fun handleSpecialDay(app: FadhakkirApp) {
        val offset = app.prefsRepo.getSnapshot().hijriOffsetDays
        val event = app.hijriManager.detectSpecialDay(offsetDays = offset) ?: return

        app.notifier.showDhikrNotification(
            notificationId = 3001,
            channelId = FadhakkirNotificationManager.CHANNEL_SPECIAL_DAYS,
            title = event.title,
            dhikrText = event.dhikrText,
            reference = event.source
        )
    }
}
