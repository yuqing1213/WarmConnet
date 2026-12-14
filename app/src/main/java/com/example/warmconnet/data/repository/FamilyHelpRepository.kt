package com.example.warmconnet.data.repository

import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.FamilyMemberEntity
import com.example.warmconnet.data.db.FamilyVoicePromptEntity
import com.example.warmconnet.data.db.HelpRequestEntity
import kotlinx.coroutines.flow.Flow

class FamilyHelpRepository(private val db: AppDatabase) {

    val familyMembers: Flow<List<FamilyMemberEntity>> = db.familyMemberDao().getAllMembers()
    val helpRequests: Flow<List<HelpRequestEntity>> = db.helpRequestDao().getAllRequests()
    val familyVoicePrompts: Flow<List<FamilyVoicePromptEntity>> = db.familyVoicePromptDao().getAllPrompts()

    suspend fun insertFamilyMember(member: FamilyMemberEntity): Long {
        return db.familyMemberDao().insertMember(member)
    }

    suspend fun deleteFamilyMember(id: Long) {
        db.familyMemberDao().deleteMember(id)
    }

    suspend fun createHelpRequest(request: HelpRequestEntity): Long {
        return db.helpRequestDao().insertRequest(request)
    }

    suspend fun updateRequestReply(
        requestId: Long,
        replyText: String,
        replyAudioPath: String?,
        annotatedScreenshotPath: String?,
        status: String
    ) {
        db.helpRequestDao().updateReply(requestId, replyText, replyAudioPath, annotatedScreenshotPath, status)
    }

    suspend fun cleanupExpiredRequests(currentTime: Long) {
        db.helpRequestDao().deleteExpiredRequests(currentTime)
    }

    suspend fun deleteHelpRequest(id: Long) {
        db.helpRequestDao().deleteRequest(id)
    }

    suspend fun clearAllHelpRequests() {
        db.helpRequestDao().clearAllRequests()
    }

    suspend fun insertVoicePrompt(prompt: FamilyVoicePromptEntity): Long {
        return db.familyVoicePromptDao().insertPrompt(prompt)
    }

    suspend fun deleteVoicePrompt(id: Long) {
        db.familyVoicePromptDao().deletePrompt(id)
    }
}