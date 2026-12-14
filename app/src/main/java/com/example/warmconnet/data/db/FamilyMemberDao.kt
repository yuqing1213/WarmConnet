package com.example.warmconnet.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyMemberDao {
    @Query("SELECT * FROM family_member")
    fun getAllMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT COUNT(*) FROM family_member")
    suspend fun getCount(): Int

    @Query("SELECT * FROM family_member")
    suspend fun getAllMembersList(): List<FamilyMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMemberEntity): Long

    @Query("DELETE FROM family_member WHERE id = :id")
    suspend fun deleteMember(id: Long)
}