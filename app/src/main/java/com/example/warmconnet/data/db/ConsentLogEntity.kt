package com.example.warmconnet.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "consent_log")
data class ConsentLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "profile_id") val profileId: Int = 1,
    val type: String,
    val granted: Boolean,
    val ts: Long = System.currentTimeMillis()
)