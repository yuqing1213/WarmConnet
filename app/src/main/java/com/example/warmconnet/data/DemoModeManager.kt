package com.example.warmconnet.data

import android.content.Context
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.HelpRequestEntity
import com.example.warmconnet.data.db.PracticeSessionEntity
import com.example.warmconnet.data.db.ScamCheckLogEntity

object DemoModeManager {

    suspend fun seedDemoData(context: Context) {
        val db = AppDatabase.getInstance(context)

        db.scamCheckLogDao().insertLog(
            ScamCheckLogEntity(
                source = "貼上訊息",
                domain = "water-pay.example.com",
                urlHash = "demo_hash_1",
                riskLevel = "HIGH_RISK",
                userAction = "已完成檢查並通報"
            )
        )
        db.scamCheckLogDao().insertLog(
            ScamCheckLogEntity(
                source = "案例練習",
                domain = "express-ship.example.com",
                urlHash = "demo_hash_2",
                riskLevel = "HIGH_RISK",
                userAction = "識別為假包裹詐騙"
            )
        )

        db.practiceSessionDao().insertSession(
            PracticeSessionEntity(
                flowId = 2L,
                completed = true,
                errorCount = 0,
                startedAt = System.currentTimeMillis() - 3600_000L,
                completedAt = System.currentTimeMillis() - 3500_000L
            )
        )
        db.practiceSessionDao().insertSession(
            PracticeSessionEntity(
                flowId = 99L,
                completed = true,
                errorCount = 0,
                startedAt = System.currentTimeMillis() - 7200_000L,
                completedAt = System.currentTimeMillis() - 7000_000L,
                startLocation = "大廳入口",
                destination = "掛號櫃檯",
                totalSteps = 3,
                completedSteps = 3,
                exitedMidway = false
            )
        )

        db.helpRequestDao().insertRequest(
            HelpRequestEntity(
                memberId = 1L,
                description = "媽媽手機畫面跳出不明警告，不知道怎麼按...",
                screenshotPath = null,
                audioPath = null,
                status = "已回覆",
                replyText = "媽媽不要慌！那是廣告詐騙視窗，請點擊右上角的打叉關閉即可。",
                annotatedScreenshotPath = null
            )
        )
    }

    suspend fun resetDemoData(context: Context) {
        val db = AppDatabase.getInstance(context)
        db.scamCheckLogDao().clearAllLogs()
        db.practiceSessionDao().clearAllSessions()
        db.helpRequestDao().clearAllRequests()
        seedDemoData(context)
    }
}