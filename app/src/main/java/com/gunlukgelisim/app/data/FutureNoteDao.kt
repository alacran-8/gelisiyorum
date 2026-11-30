package com.gunlukgelisim.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FutureNoteDao {
    @Query("SELECT * FROM future_notes ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<FutureNote>>

    @Query("SELECT * FROM future_notes ORDER BY createdAt DESC, id DESC")
    suspend fun getAll(): List<FutureNote>

    @Query("SELECT * FROM future_notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): FutureNote?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: FutureNote): Long

    @Update
    suspend fun update(note: FutureNote)

    @Delete
    suspend fun delete(note: FutureNote)

    @Query("UPDATE future_notes SET delivered = 1 WHERE id = :id")
    suspend fun markDelivered(id: Int)

    @Query("UPDATE future_notes SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Int, favorite: Boolean)
}
