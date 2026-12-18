package com.plainsuite.plaindue

import android.app.Application
import com.plainsuite.plaindue.data.local.PlainDueDatabase
import com.plainsuite.plaindue.data.preferences.UserPreferencesRepository
import com.plainsuite.plaindue.data.repository.DueRepository
import com.plainsuite.plaindue.notifications.ReminderScheduler

class PlainDueApplication : Application() {
    val database: PlainDueDatabase by lazy { PlainDueDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val repository: DueRepository by lazy {
        DueRepository(
            dao = database.dueItemDao(),
            preferencesRepository = preferencesRepository,
        )
    }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.schedulePeriodic(this)
    }
}
