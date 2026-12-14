package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyVoicePromptDao {
    @Query("SELECT * FROM family_voice_prompt ORDER BY created_at DESC")
    fun getAllPrompts(): Flow<List<FamilyVoicePromptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: FamilyVoicePromptEntity): Long

    @Query("DELETE FROM family_voice_prompt WHERE id = :id")
    suspend fun deletePrompt(id: Long)
}