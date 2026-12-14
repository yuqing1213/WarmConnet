package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningRecordDao {
    @Query("SELECT * FROM learning_record ORDER BY completed_at DESC")
    fun getAllRecords(): Flow<List<LearningRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: LearningRecordEntity): Long

    @Query("DELETE FROM learning_record WHERE id = :id")
    suspend fun deleteRecordById(id: Long)

    @Query("DELETE FROM learning_record")
    suspend fun clearAllRecords()
}