package com.example.warmconnet.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_record")
data class LearningRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "course_id") val courseId: Long,
    @ColumnInfo(name = "course_name") val courseName: String,
    @ColumnInfo(name = "learning_mode") val learningMode: String,
    @ColumnInfo(name = "completed_at") val completedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "correct_count") val correctCount: Int,
    @ColumnInfo(name = "error_count") val errorCount: Int,
    @ColumnInfo(name = "hint_count") val hintCount: Int,
    @ColumnInfo(name = "first_try_accuracy") val firstTryAccuracy: Float,
    @ColumnInfo(name = "is_independent") val isIndependent: Boolean
)