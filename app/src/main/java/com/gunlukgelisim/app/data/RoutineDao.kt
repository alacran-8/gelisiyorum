package com.gunlukgelisim.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine_items ORDER BY hour ASC, minute ASC, id ASC")
    fun observeAll(): Flow<List<RoutineItem>>

    @Query("SELECT * FROM routine_items ORDER BY hour ASC, minute ASC, id ASC")
    suspend fun getAll(): List<RoutineItem>

    @Query("SELECT * FROM routine_items WHERE enabled = 1 ORDER BY hour ASC, minute ASC, id ASC")
    suspend fun getEnabled(): List<RoutineItem>

    @Query("SELECT * FROM routine_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): RoutineItem?

    @Query("SELECT COUNT(*) FROM routine_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RoutineItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RoutineItem>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLogs(logs: List<DailyLog>)

    @Transaction
    suspend fun restoreWithLogs(item: RoutineItem, logs: List<DailyLog>): Long {
        val insertedId = insert(item)
        if (logs.isNotEmpty()) {
            val targetId = if (item.id == 0) insertedId.toInt() else item.id
            insertDailyLogs(logs.map { it.copy(itemId = targetId) })
        }
        return insertedId
    }

    @Update
    suspend fun update(item: RoutineItem)

    @Delete
    suspend fun delete(item: RoutineItem)

    @Query("DELETE FROM routine_items")
    suspend fun deleteAll()
}
