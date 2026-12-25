package com.fadhakkir.app.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        const val REQ_PERIODIC_DHIKR = 1001
        const val REQ_SPECIAL_DAY = 1002
        const val EXTRA_ALARM_TYPE = "alarm_type"
        const val TYPE_PERIODIC = "periodic"
        const val TYPE_SPECIAL_DAY = "special_day"
        private const val DAILY_ROLLOVER_WORK = "fadhakkir_daily_rollover"
    }

    fun canScheduleExact(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun buildExactAlarmSettingsIntent(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        } else null
    }

    fun scheduleNextPeriodicDhikr(intervalMinutes: Long) {
        val triggerAtMillis = System.currentTimeMillis() + intervalMinutes.coerceAtLeast(5L) * 60_000L
        scheduleExact(REQ_PERIODIC_DHIKR, TYPE_PERIODIC, triggerAtMillis)
    }

    fun cancelPeriodicDhikr() {
        val intent = Intent(context, DhikrAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_TYPE, TYPE_PERIODIC)
        }
        val pi = PendingIntent.getBroadcast(
            context, REQ_PERIODIC_DHIKR, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun scheduleSpecialDayReminder(triggerAtMillis: Long) {
        scheduleExact(REQ_SPECIAL_DAY, TYPE_SPECIAL_DAY, triggerAtMillis)
    }

    fun ensureDailyRolloverWorker() {
        val request = PeriodicWorkRequestBuilder<DailyRolloverWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_ROLLOVER_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleExact(requestCode: Int, type: String, triggerAtMillis: Long) {
        val intent = Intent(context, DhikrAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (canScheduleExact()) {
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
}
