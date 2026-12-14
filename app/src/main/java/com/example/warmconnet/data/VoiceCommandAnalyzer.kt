package com.example.warmconnet.data

import com.example.warmconnet.learning.PhoneLesson
import com.example.warmconnet.learning.voiceLesson

enum class VoiceCommandType(
    val featureName: String,
    val targetRoute: String
) {
    HOSPITAL_REGISTRATION("看病掛號", "hospital"),
    CALL_RIDE("我要叫車", "taxi"),
    SCAM_CHECK("防詐安心查", "scam_check"),
    SMARTPHONE_LEARNING("手機自主學習", "learning"),
    FAMILY_HELP("家人幫幫我", "family_help"),
    HOSPITAL_GUIDE("醫院方向引導", "direction_guide"),
    PRACTICE_HISTORY("練習紀錄", "practice_history"),
    UNKNOWN("看病掛號", "hospital")
}

data class VoiceCommandResult(
    val commandType: VoiceCommandType,
    val recognizedText: String,
    val featureName: String,
    val targetRoute: String,
    val confirmationText: String
)

object VoiceCommandAnalyzer {

    fun analyze(text: String, language: String = "國語"): VoiceCommandResult {
        val cleanText = text.lowercase().trim()

        val lesson = voiceLesson(cleanText)

        val commandType = when {
            lesson == PhoneLesson.TAXI -> VoiceCommandType.CALL_RIDE
            lesson == PhoneLesson.HOSPITAL -> VoiceCommandType.HOSPITAL_REGISTRATION

            containsAny(cleanText, "詐騙", "查簡訊", "檢查訊息", "防詐", "簡訊", "詐騙嗎", "查詐", "學防詐") ->
                VoiceCommandType.SCAM_CHECK

            containsAny(cleanText, "學手機", "學 line", "學line", "傳照片", "學視訊", "手機學習", "教我用", "學拍照", "打電話", "學防詐", "自主學習", "拍照") ->
                VoiceCommandType.SMARTPHONE_LEARNING

            containsAny(cleanText, "找家人", "找女兒", "找兒子", "孩子看", "聯絡家人", "家人幫", "求助", "找孩子") ->
                VoiceCommandType.FAMILY_HELP

            containsAny(cleanText, "醫院方向", "醫院在哪", "怎麼去醫院", "地圖", "導航", "引導") ->
                VoiceCommandType.HOSPITAL_GUIDE

            containsAny(cleanText, "練習紀錄", "歷史紀錄", "查看紀錄", "日誌", "學習紀錄") ->
                VoiceCommandType.PRACTICE_HISTORY

            else -> VoiceCommandType.UNKNOWN
        }

        val featureName = commandType.featureName

        val confirmationText = if (language == "台語") {
            "我聽到您想欲「$featureName」，對無？"
        } else {
            "我聽到您想要「$featureName」，對嗎？"
        }

        return VoiceCommandResult(
            commandType = commandType,
            recognizedText = text,
            featureName = featureName,
            targetRoute = commandType.targetRoute,
            confirmationText = confirmationText
        )
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { text.contains(it) }
    }
}