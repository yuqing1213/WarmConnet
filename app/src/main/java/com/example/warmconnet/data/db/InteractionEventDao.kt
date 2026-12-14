package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InteractionEventDao {
    @Query("SELECT * FROM interaction_event ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<InteractionEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: InteractionEvent)
}