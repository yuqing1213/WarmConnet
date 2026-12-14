package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScamCheckLogDao {
    @Query("SELECT * FROM scam_check_log ORDER BY created_at DESC")
    fun getAllLogs(): Flow<List<ScamCheckLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ScamCheckLogEntity): Long

    @Query("DELETE FROM scam_check_log WHERE id = :id")
    suspend fun deleteLogById(id: Long)

    @Query("DELETE FROM scam_check_log")
    suspend fun clearAllLogs()
}