package com.example.warmconnet.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val userName: String = "阿公/阿嬤",
    val language: String = "國語", // "國語" 或 "台語"
    val fontSizeScale: Float = 1.0f, // 1.0 = 20sp, 1.2 = 24sp, 1.4 = 28sp
    val isDarkTheme: Boolean = true, // 預設深色低眩光
    val voiceSpeed: String = "標準", // "慢速", "標準", "快速"
    val vibrationEnabled: Boolean = true, // 振動回饋
    val antiDebounceMs: Long = 300L // 防連點時間 (0 至 500 ms)
)