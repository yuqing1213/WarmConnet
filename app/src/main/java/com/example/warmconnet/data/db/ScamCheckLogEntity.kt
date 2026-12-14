package com.example.warmconnet.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scam_check_log")
data class ScamCheckLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "profile_id") val profileId: Int = 1,
    val source: String,
    val domain: String,
    @ColumnInfo(name = "url_hash") val urlHash: String,
    @ColumnInfo(name = "risk_level") val riskLevel: String,
    @ColumnInfo(name = "user_action") val userAction: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)