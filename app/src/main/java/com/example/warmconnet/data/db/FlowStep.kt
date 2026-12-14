package com.example.warmconnet.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flow_step")
data class FlowStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flowId: Long,
    val stepOrder: Int,
    val title: String,
    val content: String,
    val actionType: String
)