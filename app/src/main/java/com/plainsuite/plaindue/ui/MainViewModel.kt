package com.plainsuite.plaindue.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.plainsuite.plaindue.PlainDueApplication
import com.plainsuite.plaindue.data.backup.ImportMode
import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.CategoryFilter
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.RepeatFrequency
import com.plainsuite.plaindue.data.model.ThemeMode
import com.plainsuite.plaindue.data.preferences.UserPreferences
import com.plainsuite.plaindue.domain.DueItemDisplay
import com.plainsuite.plaindue.domain.DueScheduleCalculator
import com.plainsuite.plaindue.domain.SummaryMetrics
import com.plainsuite.plaindue.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

enum class AppTab(val label: String) {
    DUE("Due"),
    SUMMARY("Summary"),
}

data class PendingImport(
    val rawJson: String,
    val itemCount: Int,
)

data class PlainDueUiState(
    val isLoaded: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val selectedFilter: CategoryFilter = CategoryFilter.ALL,
    val allDisplayItems: List<DueItemDisplay> = emptyList(),
    val filteredItems: List<DueItemDisplay> = emptyList(),
    val summaryMetrics: SummaryMetrics = SummaryMetrics(
        monthlySubscriptionsCents = 0L,
        yearlySubscriptionsCents = 0L,
        currencySymbol = "$",
        dueThisWeekCount = 0,
        activeTrackersCount = 0,
        expiredItems = emptyList(),
    ),
    val editingItem: DueItemEntity? = null,
    val isSheetOpen: Boolean = false,
    val pendingImport: PendingImport? = null,
    val statusMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PlainDueApplication
    private val repository = app.repository

    private val selectedFilter = MutableStateFlow(CategoryFilter.ALL)
    private val sheetState = MutableStateFlow<Pair<Boolean, DueItemEntity?>>(false to null)
    private val pendingImport = MutableStateFlow<PendingImport?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PlainDueUiState> = combine(
        repository.activeItems,
        repository.preferences,
        selectedFilter,
        sheetState,
        combine(pendingImport, statusMessage) { imp, msg -> imp to msg },
    ) { items, prefs, filter, sheet, extra ->
        val today = LocalDate.now()
        val displays = items.map { DueScheduleCalculator.toDisplay(it, today) }
        val sortedAll = DueScheduleCalculator.sortForUpcomingList(displays)
        val filtered = if (filter.category == null) {
            sortedAll
        } else {
            sortedAll.filter { it.entity.category == filter.category }
        }
        val summary = DueScheduleCalculator.computeSummary(
            items = sortedAll,
            defaultCurrencySymbol = prefs.currencySymbol,
        )
        PlainDueUiState(
            isLoaded = true,
            preferences = prefs,
            selectedFilter = filter,
            allDisplayItems = sortedAll,
            filteredItems = filtered,
            summaryMetrics = summary,
            editingItem = sheet.second,
            isSheetOpen = sheet.first,
            pendingImport = extra.first,
            statusMessage = extra.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlainDueUiState(),
    )

    fun selectFilter(filter: CategoryFilter) {
        selectedFilter.value = filter
    }

    fun openAddSheet() {
        sheetState.value = true to null
    }

    fun openEditSheet(item: DueItemEntity) {
        sheetState.value = true to item
    }

    fun closeSheet() {
        sheetState.value = false to null
    }

    fun saveItem(
        existingId: Long?,
        existingCreatedEpochDay: Long?,
        title: String,
        category: DueCategory,
        targetDateEpochDay: Long,
        repeatFrequency: RepeatFrequency,
        costCents: Long?,
        reminderEnabled: Boolean,
        reminderDaysBefore: Int,
        notes: String,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        val prefs = uiState.value.preferences
        val todayEpoch = LocalDate.now().toEpochDay()
        val entity = DueItemEntity(
            id = existingId ?: 0L,
            title = cleanTitle,
            category = category,
            targetDateEpochDay = targetDateEpochDay,
            createdAtEpochDay = existingCreatedEpochDay ?: todayEpoch,
            repeatFrequency = repeatFrequency,
            costCents = costCents,
            currencySymbol = prefs.currencySymbol,
            reminderEnabled = reminderEnabled,
            reminderDaysBefore = reminderDaysBefore,
            notes = notes.trim(),
            isArchived = false,
        )
        viewModelScope.launch {
            repository.saveItem(entity)
            if (reminderEnabled) {
                ReminderScheduler.triggerImmediateCheck(app)
            }
            sheetState.value = false to null
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            repository.deleteItem(id)
            sheetState.value = false to null
        }
    }

    fun clearExpiredItems() {
        val expiredIds = uiState.value.summaryMetrics.expiredItems.map { it.entity.id }
        if (expiredIds.isEmpty()) return
        viewModelScope.launch {
            repository.deleteItems(expiredIds)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setDefaultReminderDays(days: Int) {
        viewModelScope.launch {
            repository.setDefaultReminderDays(days)
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val result = runCatching {
                val json = repository.exportBackupJson()
                withContext(Dispatchers.IO) {
                    app.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file")
                }
            }
            statusMessage.update {
                if (result.isSuccess) "Backup exported" else "Export failed"
            }
        }
    }

    fun prepareImportFromUri(uri: Uri) {
        viewModelScope.launch {
            val rawResult = runCatching {
                withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Unable to read backup file")
                }
            }
            val raw = rawResult.getOrNull()
            if (raw == null) {
                statusMessage.value = "Unable to read backup file"
                return@launch
            }
            val parsed = com.plainsuite.plaindue.data.backup.DueBackupJson.parseFromJson(raw)
            parsed.onSuccess { backup ->
                pendingImport.value = PendingImport(
                    rawJson = raw,
                    itemCount = backup.items.size,
                )
            }.onFailure {
                statusMessage.value = "Invalid backup file"
            }
        }
    }

    fun confirmImport(mode: ImportMode) {
        val pending = pendingImport.value ?: return
        pendingImport.value = null
        viewModelScope.launch {
            repository.importBackupJson(pending.rawJson, mode)
                .onSuccess { count ->
                    statusMessage.value = when (mode) {
                        ImportMode.MERGE -> "Merged $count items"
                        ImportMode.REPLACE -> "Restored $count items"
                    }
                    ReminderScheduler.triggerImmediateCheck(app)
                }
                .onFailure {
                    statusMessage.value = "Import failed"
                }
        }
    }

    fun cancelImport() {
        pendingImport.value = null
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
