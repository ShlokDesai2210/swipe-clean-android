package com.swipeclean.app

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val PREFERENCES_NAME = "swipe_clean_preferences"
    private const val REMINDERS_ENABLED_KEY = "weekly_reminders_enabled"
    private const val WEEKLY_REMINDER_WORK = "weekly_cleanup_reminder"

    fun areRemindersEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getBoolean(REMINDERS_ENABLED_KEY, false)

    fun enableWeeklyReminder(context: Context) {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(REMINDERS_ENABLED_KEY, true)
            .apply()

        val request = PeriodicWorkRequestBuilder<WeeklyCleanupReminderWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(7, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(
                WEEKLY_REMINDER_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
    }

    fun disableReminder(context: Context) {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(REMINDERS_ENABLED_KEY, false)
            .apply()
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WEEKLY_REMINDER_WORK)
    }
}
