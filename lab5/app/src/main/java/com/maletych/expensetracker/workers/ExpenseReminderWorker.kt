package com.maletych.expensetracker.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.maletych.expensetracker.data.local.AppDatabase
import com.maletych.expensetracker.ui.components.formatMoney
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Фонова задача: щовечора нагадує зафіксувати витрати.
 * Додатково читає з Room, скільки вже записано сьогодні.
 */
class ExpenseReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val dao = AppDatabase.getInstance(applicationContext).expenseDao()
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayTotal = dao.getTotalForPeriod(startOfDay, startOfDay + DAY_MS).first()

        val text = if (todayTotal > 0) {
            "Сьогодні вже записано ${formatMoney(todayTotal)}. Нічого не забули?"
        } else {
            "Сьогодні ще немає жодного запису. Натисніть, щоб додати витрату."
        }
        NotificationHelper.showReminder(
            applicationContext,
            "💰 Не забудьте зафіксувати сьогоднішні витрати!",
            text
        )
        Result.success()
    } catch (e: Exception) {
        Result.retry()
    }

    companion object {
        private const val DAY_MS = 24 * 60 * 60 * 1000L
    }
}
