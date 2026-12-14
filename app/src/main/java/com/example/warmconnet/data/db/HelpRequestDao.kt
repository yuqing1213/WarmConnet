package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HelpRequestDao {
    @Query("SELECT * FROM help_request ORDER BY created_at DESC")
    fun getAllRequests(): Flow<List<HelpRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: HelpRequestEntity): Long

    @Query("""
        UPDATE help_request 
        SET reply_text = :replyText, 
            reply_audio_path = :replyAudioPath, 
            annotated_screenshot_path = :annotatedPath, 
            status = :status 
        WHERE id = :requestId
    """)
    suspend fun updateReply(
        requestId: Long,
        replyText: String,
        replyAudioPath: String?,
        annotatedPath: String?,
        status: String
    )

    @Query("DELETE FROM help_request WHERE expires_at < :currentTime")
    suspend fun deleteExpiredRequests(currentTime: Long)

    @Query("DELETE FROM help_request WHERE id = :id")
    suspend fun deleteRequest(id: Long)

    @Query("DELETE FROM help_request")
    suspend fun clearAllRequests()
}