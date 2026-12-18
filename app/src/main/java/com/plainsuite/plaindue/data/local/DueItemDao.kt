package com.plainsuite.plaindue.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DueItemDao {
    @Query("SELECT * FROM due_items WHERE isArchived = 0 ORDER BY targetDateEpochDay ASC, id ASC")
    fun observeActiveItems(): Flow<List<DueItemEntity>>

    @Query("SELECT * FROM due_items ORDER BY targetDateEpochDay ASC, id ASC")
    suspend fun getAllSnapshot(): List<DueItemEntity>

    @Query("SELECT * FROM due_items WHERE isArchived = 0 ORDER BY targetDateEpochDay ASC, id ASC")
    suspend fun getActiveItemsSnapshot(): List<DueItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DueItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DueItemEntity>)

    @Update
    suspend fun update(item: DueItemEntity)

    @Query("DELETE FROM due_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM due_items WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM due_items")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<DueItemEntity>) {
        deleteAll()
        insertAll(items)
    }
}
