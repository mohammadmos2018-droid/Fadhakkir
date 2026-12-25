package com.fadhakkir.app.scheduler

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fadhakkir.app.FadhakkirApp
import java.util.Calendar

class DailyRolloverWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as FadhakkirApp
        val settings = app.prefsRepo.getSnapshot()

        // 1. Check if today is Friday or the Day of Arafah and schedule a 9:00 AM reminder
        val specialDay = app.hijriManager.detectSpecialDay(settings.hijriOffsetDays)
        if (specialDay != null) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }
            if (cal.timeInMillis > System.currentTimeMillis()) {
                app.scheduler.scheduleSpecialDayReminder(cal.timeInMillis)
            }
        }

        // 2. Recalculate today's prayer schedule (offsets auto-adjust seasonally)
        app.prayerCalculator.calculateForDate(
            latitude = settings.latitude,
            longitude = settings.longitude,
            offsets = settings.prayerOffsets
        )

        return Result.success()
    }
}
