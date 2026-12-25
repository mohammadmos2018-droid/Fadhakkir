package com.fadhakkir.app

import android.app.Application
import com.fadhakkir.app.data.local.FadhakkirDatabase
import com.fadhakkir.app.data.local.UserPreferencesRepo
import com.fadhakkir.app.domain.calendar.HijriCalendarManager
import com.fadhakkir.app.domain.prayer.PrayerTimeCalculator
import com.fadhakkir.app.notification.FadhakkirNotificationManager
import com.fadhakkir.app.scheduler.ReminderScheduler

class FadhakkirApp : Application() {

    lateinit var database: FadhakkirDatabase
        private set
    lateinit var prefsRepo: UserPreferencesRepo
        private set
    lateinit var notifier: FadhakkirNotificationManager
        private set
    lateinit var scheduler: ReminderScheduler
        private set
    lateinit var hijriManager: HijriCalendarManager
        private set
    lateinit var prayerCalculator: PrayerTimeCalculator
        private set

    override fun onCreate() {
        super.onCreate()
        database = FadhakkirDatabase.getInstance(this)
        prefsRepo = UserPreferencesRepo(this)
        notifier = FadhakkirNotificationManager(this)
        scheduler = ReminderScheduler(this)
        hijriManager = HijriCalendarManager()
        prayerCalculator = PrayerTimeCalculator()

        notifier.createChannels()
        scheduler.ensureDailyRolloverWorker()
    }
}
