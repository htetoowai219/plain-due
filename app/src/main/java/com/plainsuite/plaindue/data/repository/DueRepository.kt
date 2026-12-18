package com.plainsuite.plaindue.data.repository

import com.plainsuite.plaindue.data.backup.DueBackupJson
import com.plainsuite.plaindue.data.backup.ImportMode
import com.plainsuite.plaindue.data.local.DueItemDao
import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.ThemeMode
import com.plainsuite.plaindue.data.preferences.UserPreferences
import com.plainsuite.plaindue.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class DueRepository(
    private val dao: DueItemDao,
    private val preferencesRepository: UserPreferencesRepository,
) {
    val activeItems: Flow<List<DueItemEntity>> = dao.observeActiveItems()
    val preferences: Flow<UserPreferences> = preferencesRepository.preferences

    suspend fun saveItem(item: DueItemEntity): Long {
        return if (item.id == 0L) {
            dao.insert(item)
        } else {
            dao.update(item)
            item.id
        }
    }

    suspend fun deleteItem(id: Long) {
        dao.deleteById(id)
    }

    suspend fun deleteItems(ids: List<Long>) {
        if (ids.isEmpty()) return
        dao.deleteByIds(ids)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        preferencesRepository.setThemeMode(mode)
    }

    suspend fun setDefaultReminderDays(days: Int) {
        preferencesRepository.setDefaultReminderDays(days)
    }

    suspend fun setCurrencySymbol(symbol: String) {
        preferencesRepository.setCurrencySymbol(symbol)
    }

    suspend fun exportBackupJson(): String {
        val items = dao.getAllSnapshot()
        return DueBackupJson.exportToJson(items)
    }

    suspend fun importBackupJson(rawJson: String, mode: ImportMode): Result<Int> {
        return DueBackupJson.parseFromJson(rawJson).map { parsed ->
            when (mode) {
                ImportMode.REPLACE -> dao.replaceAll(parsed.items)
                ImportMode.MERGE -> {
                    val existing = dao.getAllSnapshot()
                    val existingKeys = existing.map {
                        Triple(it.title.lowercase(), it.category, it.targetDateEpochDay)
                    }.toSet()
                    val toInsert = parsed.items.filter { item ->
                        Triple(item.title.lowercase(), item.category, item.targetDateEpochDay) !in existingKeys
                    }
                    if (toInsert.isNotEmpty()) {
                        dao.insertAll(toInsert)
                    }
                    return@map toInsert.size
                }
            }
            parsed.items.size
        }
    }
}
