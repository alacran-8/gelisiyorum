package com.gunlukgelisim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyMoodDao {
    @Query("SELECT * FROM daily_mood WHERE date = :date LIMIT 1")
    fun observeByDate(date: String): Flow<DailyMood?>

    @Query("SELECT * FROM daily_mood WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): DailyMood?

    @Query("SELECT * FROM daily_mood ORDER BY date ASC")
    fun observeAll(): Flow<List<DailyMood>>

    @Query("SELECT * FROM daily_mood WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getRange(startDate: String, endDate: String): List<DailyMood>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mood: DailyMood)
}
