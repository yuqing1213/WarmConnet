package com.example.warmconnet.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interaction_event")
data class InteractionEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String,
    val eventDetail: String,
    val timestamp: Long = System.currentTimeMillis()
)