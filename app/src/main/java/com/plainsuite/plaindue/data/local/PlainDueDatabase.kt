package com.plainsuite.plaindue.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.plainsuite.plaindue.data.model.DueCategory
import com.plainsuite.plaindue.data.model.RepeatFrequency

class DueConverters {
    @TypeConverter
    fun fromCategory(value: DueCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): DueCategory =
        runCatching { DueCategory.valueOf(value) }.getOrDefault(DueCategory.EVENT)

    @TypeConverter
    fun fromRepeatFrequency(value: RepeatFrequency): String = value.name

    @TypeConverter
    fun toRepeatFrequency(value: String): RepeatFrequency =
        runCatching { RepeatFrequency.valueOf(value) }.getOrDefault(RepeatFrequency.ONE_TIME)
}

@Database(
    entities = [DueItemEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(DueConverters::class)
abstract class PlainDueDatabase : RoomDatabase() {
    abstract fun dueItemDao(): DueItemDao

    companion object {
        @Volatile
        private var instance: PlainDueDatabase? = null

        fun getInstance(context: Context): PlainDueDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlainDueDatabase::class.java,
                    "plain_due.db",
                ).build().also { instance = it }
            }
        }
    }
}
