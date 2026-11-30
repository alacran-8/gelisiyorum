package com.gunlukgelisim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs WHERE date = :date")
    fun observeByDate(date: String): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date")
    suspend fun getByDate(date: String): List<DailyLog>

    @Query("SELECT * FROM daily_logs WHERE date = :date AND itemId = :itemId LIMIT 1")
    suspend fun getByDateAndItem(date: String, itemId: Int): DailyLog?

    @Query("SELECT * FROM daily_logs WHERE itemId = :itemId")
    suspend fun getByItemId(itemId: Int): List<DailyLog>

    @Query("SELECT * FROM daily_logs WHERE date BETWEEN :startDate AND :endDate")
    fun observeRange(startDate: String, endDate: String): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getRange(startDate: String, endDate: String): List<DailyLog>

    @Query("SELECT * FROM daily_logs ORDER BY date ASC")
    fun observeAll(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs ORDER BY date ASC")
    suspend fun getAll(): List<DailyLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailyLog)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAll()
}
