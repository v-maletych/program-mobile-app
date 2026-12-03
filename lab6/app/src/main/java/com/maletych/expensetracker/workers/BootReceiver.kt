package com.maletych.expensetracker.workers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Відновлює розклад нагадувань після перезавантаження / оновлення застосунку. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            ReminderScheduler.scheduleDaily(context)
        }
    }
}
