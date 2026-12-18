package com.plainsuite.plaindue.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.plainsuite.plaindue.data.model.ReminderLeadTime
import com.plainsuite.plaindue.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "plain_due_preferences")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val defaultReminderDays: Int = ReminderLeadTime.SEVEN_DAYS.days,
    val currencySymbol: String = "$",
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_REMINDER_DAYS = intPreferencesKey("default_reminder_days")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val SENT_REMINDER_KEYS = stringSetPreferencesKey("sent_reminder_keys")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]
            ?.let { raw -> runCatching { ThemeMode.valueOf(raw) }.getOrNull() }
            ?: ThemeMode.DARK
        val reminderDays = prefs[Keys.DEFAULT_REMINDER_DAYS] ?: ReminderLeadTime.SEVEN_DAYS.days
        val currency = prefs[Keys.CURRENCY_SYMBOL]?.takeIf { it.isNotBlank() } ?: "$"
        UserPreferences(
            themeMode = theme,
            defaultReminderDays = reminderDays,
            currencySymbol = currency,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setDefaultReminderDays(days: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_REMINDER_DAYS] = days
        }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        val sanitized = symbol.trim().ifEmpty { "$" }
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = sanitized
        }
    }

    suspend fun getSentReminderKeys(): Set<String> {
        return context.dataStore.data.first()[Keys.SENT_REMINDER_KEYS] ?: emptySet()
    }

    suspend fun recordSentReminderKeys(newKeys: Set<String>) {
        if (newKeys.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SENT_REMINDER_KEYS] ?: emptySet()
            // Keep bounded history to prevent unbounded preference growth
            prefs[Keys.SENT_REMINDER_KEYS] = (current + newKeys).toList().takeLast(250).toSet()
        }
    }
}
