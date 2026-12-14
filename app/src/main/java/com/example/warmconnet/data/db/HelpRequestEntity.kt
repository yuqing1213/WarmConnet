package com.example.warmconnet.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "help_request")
data class HelpRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "profile_id") val profileId: Int = 1,
    @ColumnInfo(name = "member_id") val memberId: Long,
    val description: String,
    @ColumnInfo(name = "screenshot_path") val screenshotPath: String?,
    @ColumnInfo(name = "audio_path") val audioPath: String?,
    val status: String = "待處理", // "待處理", "已查看", "已回覆", "已過期"
    @ColumnInfo(name = "reply_text") val replyText: String? = null,
    @ColumnInfo(name = "reply_audio_path") val replyAudioPath: String? = null,
    @ColumnInfo(name = "annotated_screenshot_path") val annotatedScreenshotPath: String? = null,
    @ColumnInfo(name = "expires_at") val expiresAt: Long = System.currentTimeMillis() + 72 * 3600 * 1000L,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)