package com.example.warmconnet.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_flow")
data class TaskFlow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flowName: String,
    val category: String,
    val description: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)