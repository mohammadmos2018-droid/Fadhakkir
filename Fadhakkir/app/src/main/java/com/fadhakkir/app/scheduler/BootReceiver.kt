package com.fadhakkir.app.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fadhakkir.app.FadhakkirApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as FadhakkirApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.prefsRepo.getSnapshot()
                if (settings.remindersEnabled) {
                    app.scheduler.scheduleNextPeriodicDhikr(settings.intervalMinutes)
                }
                app.scheduler.ensureDailyRolloverWorker()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
