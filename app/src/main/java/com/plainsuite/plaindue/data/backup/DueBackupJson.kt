package com.plainsuite.plaindue.data.backup

import com.plainsuite.plaindue.data.local.DueItemEntity
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.RepeatFrequency
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

enum class ImportMode {
    MERGE,
    REPLACE,
}

data class ParsedBackup(
    val schemaVersion: Int,
    val items: List<DueItemEntity>,
)

object DueBackupJson {
    const val CURRENT_SCHEMA_VERSION = 1

    fun exportToJson(items: List<DueItemEntity>): String {
        val root = JSONObject().apply {
            put("app", "Plain Due")
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("exportedAt", Instant.now().toString())
        }
        val itemsArray = JSONArray()
        for (item in items) {
            itemsArray.put(
                JSONObject().apply {
                    put("title", item.title)
                    put("category", item.category.name)
                    put("targetDateEpochDay", item.targetDateEpochDay)
                    put("createdAtEpochDay", item.createdAtEpochDay)
                    put("repeatFrequency", item.repeatFrequency.name)
                    if (item.costCents != null) {
                        put("costCents", item.costCents)
                    } else {
                        put("costCents", JSONObject.NULL)
                    }
                    put("currencySymbol", item.currencySymbol)
                    put("reminderEnabled", item.reminderEnabled)
                    put("reminderDaysBefore", item.reminderDaysBefore)
                    put("notes", item.notes)
                    put("isArchived", item.isArchived)
                }
            )
        }
        root.put("items", itemsArray)
        return root.toString(2)
    }

    fun parseFromJson(rawJson: String): Result<ParsedBackup> = runCatching {
        val root = JSONObject(rawJson)
        val schemaVersion = root.optInt("schemaVersion", -1)
        require(schemaVersion in 1..CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version"
        }
        val array = root.optJSONArray("items")
            ?: throw IllegalArgumentException("Backup file is missing items")

        val parsedItems = buildList {
            for (index in 0 until array.length()) {
                val obj = array.getJSONObject(index)
                val title = obj.optString("title", "").trim()
                if (title.isEmpty()) continue

                val category = obj.optString("category", DueCategory.EVENT.name)
                    .let { raw -> runCatching { DueCategory.valueOf(raw) }.getOrDefault(DueCategory.EVENT) }
                val repeat = obj.optString("repeatFrequency", RepeatFrequency.ONE_TIME.name)
                    .let { raw -> runCatching { RepeatFrequency.valueOf(raw) }.getOrDefault(RepeatFrequency.ONE_TIME) }

                val targetDay = obj.getLong("targetDateEpochDay")
                val createdDay = obj.optLong("createdAtEpochDay", targetDay)
                val costCents = if (obj.isNull("costCents") || !obj.has("costCents")) {
                    null
                } else {
                    obj.getLong("costCents")
                }

                add(
                    DueItemEntity(
                        id = 0L,
                        title = title,
                        category = category,
                        targetDateEpochDay = targetDay,
                        createdAtEpochDay = createdDay,
                        repeatFrequency = repeat,
                        costCents = costCents,
                        currencySymbol = obj.optString("currencySymbol", "$").ifBlank { "$" },
                        reminderEnabled = obj.optBoolean("reminderEnabled", false),
                        reminderDaysBefore = obj.optInt("reminderDaysBefore", 7).coerceAtLeast(1),
                        notes = obj.optString("notes", ""),
                        isArchived = obj.optBoolean("isArchived", false),
                    )
                )
            }
        }
        ParsedBackup(schemaVersion = schemaVersion, items = parsedItems)
    }
}
