package com.example.warmconnet.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_voice_prompt")
data class FamilyVoicePromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "phrase_key") val phraseKey: String,
    @ColumnInfo(name = "phrase_text") val phraseText: String,
    @ColumnInfo(name = "audio_path") val audioPath: String,
    val context: String, // 例如 "ENCOURAGEMENT", "LEARNING_COMPLETE", "HELP_REPLY"
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)