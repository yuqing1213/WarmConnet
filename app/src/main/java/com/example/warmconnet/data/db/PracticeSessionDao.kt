package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PracticeSessionDao {
    @Query("SELECT * FROM practice_session ORDER BY completed_at DESC")
    fun getAllSessions(): Flow<List<PracticeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSessionEntity): Long

    @Query("DELETE FROM practice_session WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    @Query("DELETE FROM practice_session")
    suspend fun clearAllSessions()
}