package com.example.warmconnet.data.repository

import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.ConsentLogEntity
import com.example.warmconnet.data.db.ScamCheckLogEntity
import kotlinx.coroutines.flow.Flow

class ScamRepository(private val db: AppDatabase) {

    val allScamLogs: Flow<List<ScamCheckLogEntity>> = db.scamCheckLogDao().getAllLogs()

    suspend fun saveScamLog(log: ScamCheckLogEntity): Long {
        return db.scamCheckLogDao().insertLog(log)
    }

    suspend fun deleteScamLog(id: Long) {
        db.scamCheckLogDao().deleteLogById(id)
    }

    suspend fun clearAllScamLogs() {
        db.scamCheckLogDao().clearAllLogs()
    }

    suspend fun logConsent(type: String, granted: Boolean): Long {
        return db.consentLogDao().insertConsent(
            ConsentLogEntity(
                type = type,
                granted = granted
            )
        )
    }
}