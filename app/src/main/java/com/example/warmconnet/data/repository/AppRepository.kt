package com.example.warmconnet.data.repository

import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.InteractionEvent
import com.example.warmconnet.data.db.TaskFlow
import com.example.warmconnet.data.db.UserProfile
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    val userProfile: Flow<UserProfile?> = db.userProfileDao().getUserProfile()
    val interactionEvents: Flow<List<InteractionEvent>> = db.interactionEventDao().getAllEvents()
    val taskFlows: Flow<List<TaskFlow>> = db.taskFlowDao().getAllFlows()

    suspend fun ensureInitialData() {
        if (db.userProfileDao().getUserProfileOnce() == null) {
            db.userProfileDao().insertOrUpdate(UserProfile())
        }
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        db.userProfileDao().insertOrUpdate(profile)
    }

    suspend fun logEvent(eventType: String, eventDetail: String) {
        db.interactionEventDao().insertEvent(
            InteractionEvent(
                eventType = eventType,
                eventDetail = eventDetail
            )
        )
    }
}