package com.maletych.expensetracker.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Планування нагадувань через WorkManager. */
object ReminderScheduler {
    private const val DAILY_WORK = "daily_expense_reminder"
    private const val TEST_WORK = "test_expense_reminder"
    const val REMINDER_HOUR = 20

    /** Скільки мілісекунд лишилось до найближчих [hour]:00. */
    fun delayUntil(hour: Int, now: Calendar = Calendar.getInstance()): Long {
        val target = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_MONTH, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }

    /**
     * Щоденне періодичне нагадування о 20:00. WorkManager зберігає задачі у
     * власній БД і сам відновлює їх після перезавантаження; [BootReceiver]
     * додатково перераховує initialDelay, щоб час не «зсувався».
     */
    fun scheduleDaily(context: Context, policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.UPDATE) {
        val request = PeriodicWorkRequestBuilder<ExpenseReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayUntil(REMINDER_HOUR), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(DAILY_WORK, policy, request)
    }

    /** Одноразовий запуск для перевірки (тестова кнопка в UI). */
    fun runNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<ExpenseReminderWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(TEST_WORK, ExistingWorkPolicy.REPLACE, request)
    }
}
