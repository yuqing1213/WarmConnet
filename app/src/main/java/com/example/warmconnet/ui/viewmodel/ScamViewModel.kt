package com.example.warmconnet.ui.viewmodel

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warmconnet.data.ScamAnalysisResult
import com.example.warmconnet.data.ScamAnalyzer
import com.example.warmconnet.data.ScamRiskLevel
import com.example.warmconnet.data.VoiceManager
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.ScamCheckLogEntity
import com.example.warmconnet.data.repository.AppRepository
import com.example.warmconnet.data.repository.ScamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScamViewModel(application: Application) : AndroidViewModel(application) {

    private val scamRepo = ScamRepository(AppDatabase.getInstance(application))
    private val appRepo = AppRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _analysisResult = MutableStateFlow<ScamAnalysisResult?>(null)
    val analysisResult: StateFlow<ScamAnalysisResult?> = _analysisResult.asStateFlow()

    val scamLogs: StateFlow<List<ScamCheckLogEntity>> = scamRepo.allScamLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _ttsNotice = MutableStateFlow<String?>(null)
    val ttsNotice: StateFlow<String?> = _ttsNotice.asStateFlow()

    private val _showChildDemoDialog = MutableStateFlow(false)
    val showChildDemoDialog: StateFlow<Boolean> = _showChildDemoDialog.asStateFlow()

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun handleSharedText(text: String) {
        _inputText.value = text
        viewModelScope.launch {
            scamRepo.logConsent("SHARED_INTENT", true)
        }
    }

    fun pasteFromClipboard(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipData = clipboard?.primaryClip
        if (clipData != null && clipData.itemCount > 0) {
            val pastedText = clipData.getItemAt(0).text?.toString() ?: ""
            if (pastedText.isNotBlank()) {
                _inputText.value = pastedText
                viewModelScope.launch {
                    scamRepo.logConsent("CLIPBOARD_PASTE", true)
                    appRepo.logEvent("剪貼簿讀取", "使用者點擊一鍵貼上")
                }
            }
        }
    }

    fun runAnalysis(source: String = "貼上訊息", voiceSpeed: String = "標準") {
        val text = _inputText.value
        if (text.isBlank()) {
            _ttsNotice.value = "請先貼上或輸入簡訊內容！"
            return
        }

        val result = ScamAnalyzer.analyze(text)
        _analysisResult.value = result

        viewModelScope.launch {
            scamRepo.saveScamLog(
                ScamCheckLogEntity(
                    source = source,
                    domain = result.domain.ifBlank { "未知網域" },
                    urlHash = result.urlHash,
                    riskLevel = result.riskLevel.name,
                    userAction = "已完成檢查"
                )
            )
            appRepo.logEvent("防詐檢查", "完成防詐分析: 風險=${result.riskLevel.name}")
        }

        speakResult(result, voiceSpeed)
    }

    fun speakResult(result: ScamAnalysisResult, voiceSpeed: String = "標準") {
        val riskText = when (result.riskLevel) {
            ScamRiskLevel.HIGH_RISK -> "警告！請先不要點擊，這則訊息可能有詐騙風險。"
            ScamRiskLevel.SUSPICIOUS -> "這則訊息有可疑的地方，建議先確認來源。"
            ScamRiskLevel.INDETERMINATE -> "目前無法確認這則訊息是否安全，請透過官方管道進一步查證。"
        }

        val topReason = result.reasons.firstOrNull() ?: ""
        val topRecommendation = result.recommendations.firstOrNull() ?: ""

        val textToSpeak = "$riskText 原因：$topReason。建議：$topRecommendation"

        voiceManager.speak(textToSpeak, speed = voiceSpeed) { notice ->
            _ttsNotice.value = notice
        }
    }

    fun getFormattedShareText(result: ScamAnalysisResult): String {
        val riskStr = when (result.riskLevel) {
            ScamRiskLevel.HIGH_RISK -> "【高風險詐騙警示】"
            ScamRiskLevel.SUSPICIOUS -> "【有疑慮可疑訊息】"
            ScamRiskLevel.INDETERMINATE -> "【無法確認安全訊息】"
        }
        val reasonsStr = result.reasons.joinToString("、")
        return "$riskStr\n小助檢測原因：$reasonsStr\n涉及網域：${result.domain.ifBlank { "無" }}\n（請家人協助注意，切勿點擊不明連結或提供個人資料！）"
    }

    fun stopSpeech() {
        voiceManager.stop()
    }

    fun clearTtsNotice() {
        _ttsNotice.value = null
    }

    fun openChildDemoDialog() {
        _showChildDemoDialog.value = true
        viewModelScope.launch {
            appRepo.logEvent("傳給孩子看", "點擊傳給孩子看示範功能")
        }
    }

    fun closeChildDemoDialog() {
        _showChildDemoDialog.value = false
    }

    fun deleteLog(id: Long) {
        viewModelScope.launch {
            scamRepo.deleteScamLog(id)
            appRepo.logEvent("刪除日誌", "刪除防詐紀錄 ID=$id")
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            scamRepo.clearAllScamLogs()
            appRepo.logEvent("清除日誌", "清除全部防詐檢查紀錄")
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.shutdown()
    }
}