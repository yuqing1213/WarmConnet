package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsentLogDao {
    @Query("SELECT * FROM consent_log ORDER BY ts DESC")
    fun getAllConsentLogs(): Flow<List<ConsentLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsent(log: ConsentLogEntity): Long
}