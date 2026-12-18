package com.plainsuite.plaindue.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.RepeatFrequency

@Entity(tableName = "due_items")
data class DueItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val category: DueCategory,
    val targetDateEpochDay: Long,
    val createdAtEpochDay: Long,
    val repeatFrequency: RepeatFrequency,
    val costCents: Long?,
    val currencySymbol: String,
    val reminderEnabled: Boolean,
    val reminderDaysBefore: Int,
    val notes: String,
    val isArchived: Boolean = false,
)
