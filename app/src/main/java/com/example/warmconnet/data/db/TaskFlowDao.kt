package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskFlowDao {
    @Query("SELECT * FROM task_flow ORDER BY id DESC")
    fun getAllFlows(): Flow<List<TaskFlow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlow(taskFlow: TaskFlow): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlows(taskFlows: List<TaskFlow>)
}