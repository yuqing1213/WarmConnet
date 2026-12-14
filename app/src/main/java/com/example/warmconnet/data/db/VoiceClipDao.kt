package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceClipDao {
    @Query("SELECT * FROM voice_clip WHERE request_id = :requestId")
    fun getClipsForRequest(requestId: Long): Flow<List<VoiceClipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClip(clip: VoiceClipEntity): Long
}