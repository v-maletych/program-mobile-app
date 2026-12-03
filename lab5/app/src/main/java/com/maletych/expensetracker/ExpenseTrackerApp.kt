package com.maletych.expensetracker

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import com.maletych.expensetracker.workers.NotificationHelper
import com.maletych.expensetracker.workers.ReminderScheduler

class ExpenseTrackerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
        // KEEP — не перезаписуємо вже заплановану задачу при кожному запуску
        ReminderScheduler.scheduleDaily(this, ExistingPeriodicWorkPolicy.KEEP)
    }
}
