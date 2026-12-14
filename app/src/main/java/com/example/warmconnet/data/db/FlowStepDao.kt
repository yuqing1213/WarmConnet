package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FlowStepDao {
    @Query("SELECT * FROM flow_step WHERE flowId = :flowId ORDER BY stepOrder ASC")
    fun getStepsForFlow(flowId: Long): Flow<List<FlowStep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<FlowStep>)
}