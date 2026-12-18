package com.plainsuite.plaindue.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    const val CHANNEL_ID = "plain_due_reminders"
    private const val PERIODIC_WORK_NAME = "plain_due_periodic_reminders"
    private const val IMMEDIATE_WORK_NAME = "plain_due_immediate_check"

    fun ensureNotificationChannel(context: Context) {
        DueReminderWorker.ensureChannel(context)
    }

    fun schedulePeriodic(context: Context) {
        ensureNotificationChannel(context)
        val request = PeriodicWorkRequestBuilder<DueReminderWorker>(
            6,
            TimeUnit.HOURS,
        ).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun triggerImmediateCheck(context: Context) {
        ensureNotificationChannel(context)
        val request = OneTimeWorkRequestBuilder<DueReminderWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }
}
