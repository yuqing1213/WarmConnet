package com.example.warmconnet.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "practice_session")
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "flow_id") val flowId: Long,
    val completed: Boolean,
    @ColumnInfo(name = "error_count") val errorCount: Int = 0,
    @ColumnInfo(name = "used_home_btn") val usedHomeBtn: Boolean = false,
    @ColumnInfo(name = "started_at") val startedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "completed_at") val completedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "start_location") val startLocation: String = "大廳入口",
    val destination: String = "",
    @ColumnInfo(name = "total_steps") val totalSteps: Int = 3,
    @ColumnInfo(name = "completed_steps") val completedSteps: Int = 0,
    @ColumnInfo(name = "exited_midway") val exitedMidway: Boolean = false
)