package com.plainsuite.plaindue.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.plainsuite.plaindue.MainActivity
import com.plainsuite.plaindue.R
import com.plainsuite.plaindue.data.local.PlainDueDatabase
import com.plainsuite.plaindue.data.preferences.UserPreferencesRepository
import com.plainsuite.plaindue.domain.DueScheduleCalculator
import java.time.LocalDate

class DueReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        ReminderScheduler.ensureNotificationChannel(applicationContext)

        val db = PlainDueDatabase.getInstance(applicationContext)
        val prefs = UserPreferencesRepository(applicationContext)
        val activeItems = db.dueItemDao().getActiveItemsSnapshot()
        val sentKeys = prefs.getSentReminderKeys()
        val today = LocalDate.now()
        val newlySent = mutableSetOf<String>()

        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notificationManager = NotificationManagerCompat.from(applicationContext)

        for (item in activeItems) {
            if (!item.reminderEnabled) continue
            val display = DueScheduleCalculator.toDisplay(item, today)
            if (display.isExpired) continue

            val leadDays = item.reminderDaysBefore.coerceAtLeast(0)
            if (display.daysRemaining !in 0L..leadDays.toLong()) continue

            val dedupKey = "${item.id}:${display.effectiveTargetDate.toEpochDay()}:${today.toEpochDay()}"
            if (dedupKey in sentKeys) continue

            val contentText = when (display.daysRemaining) {
                0L -> "${item.category.singularLabel} · Due today"
                1L -> "${item.category.singularLabel} · Due in 1 day"
                else -> "${item.category.singularLabel} · Due in ${display.daysRemaining} days"
            }

            val notification = NotificationCompat.Builder(
                applicationContext,
                ReminderScheduler.CHANNEL_ID,
            )
                .setSmallIcon(R.drawable.ic_boot_splash_dark)
                .setContentTitle(item.title)
                .setContentText(contentText)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(item.id.toInt(), notification)
            newlySent += dedupKey
        }

        prefs.recordSentReminderKeys(newlySent)
        return Result.success()
    }

    companion object {
        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(ReminderScheduler.CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                ReminderScheduler.CHANNEL_ID,
                "Due Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Local reminders for upcoming due dates"
            }
            manager.createNotificationChannel(channel)
        }
    }
}
