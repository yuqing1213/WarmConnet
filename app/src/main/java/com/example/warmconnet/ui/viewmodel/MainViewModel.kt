package com.example.warmconnet.ui.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warmconnet.data.VoiceCommandAnalyzer
import com.example.warmconnet.data.VoiceCommandResult
import com.example.warmconnet.data.VoiceManager
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.InteractionEvent
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VoiceState {
    IDLE,
    LISTENING,
    ANALYZING,
    CONFIRMING,
    ERROR
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val interactionEvents: StateFlow<List<InteractionEvent>> = repository.interactionEvents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _showVoiceDialog = MutableStateFlow(false)
    val showVoiceDialog: StateFlow<Boolean> = _showVoiceDialog.asStateFlow()

    private val _voiceState = MutableStateFlow(VoiceState.IDLE)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _commandResult = MutableStateFlow<VoiceCommandResult?>(null)
    val commandResult: StateFlow<VoiceCommandResult?> = _commandResult.asStateFlow()

    private val _voiceErrorMessage = MutableStateFlow<String?>(null)
    val voiceErrorMessage: StateFlow<String?> = _voiceErrorMessage.asStateFlow()

    private val _demoDialogTitle = MutableStateFlow<String?>(null)
    val demoDialogTitle: StateFlow<String?> = _demoDialogTitle.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialData()
        }
    }

    fun openVoiceDialog() {
        _showVoiceDialog.value = true
        _voiceState.value = VoiceState.IDLE
        _recognizedText.value = ""
        _commandResult.value = null
        _voiceErrorMessage.value = null
        logEvent("語音助手", "開啟語音操作助手")
    }

    fun closeVoiceDialog() {
        voiceManager.stop()
        _showVoiceDialog.value = false
        _voiceState.value = VoiceState.IDLE
    }

    fun startListening(context: Context, language: String, voiceSpeed: String) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            _voiceState.value = VoiceState.ERROR
            _voiceErrorMessage.value = "請允許麥克風權限以使用真實語音辨識。"
            return
        }

        _voiceState.value = VoiceState.LISTENING
        _voiceErrorMessage.value = null
        _recognizedText.value = ""

        voiceManager.startListening(
            language = language,
            onReadyToListen = {
                _voiceState.value = VoiceState.LISTENING
            },
            onPartialResult = { partial ->
                _recognizedText.value = partial
            },
            onResult = { resultText ->
                processRecognizedText(resultText, language, voiceSpeed)
            },
            onError = { errorMsg ->
                _voiceState.value = VoiceState.ERROR
                _voiceErrorMessage.value = errorMsg
            }
        )
    }

    fun stopListening() {
        voiceManager.stopListening()
    }

    fun processRecognizedText(text: String, language: String, voiceSpeed: String) {
        _voiceState.value = VoiceState.ANALYZING
        _recognizedText.value = text

        val result = VoiceCommandAnalyzer.analyze(text, language)
        _commandResult.value = result
        _voiceState.value = VoiceState.CONFIRMING

        logEvent("語音辨識完成", "辨識結果: '$text' -> 指向功能: '${result.featureName}'")

        voiceManager.speak(result.confirmationText, language, voiceSpeed)
    }

    fun confirmVoiceCommand(onNavigate: (String) -> Unit) {
        val result = _commandResult.value ?: return
        voiceManager.stop()
        closeVoiceDialog()

        logEvent("語音需求確認", "確認進入功能: '${result.featureName}'")

        when (result.targetRoute) {
            "demo_ride" -> openDemoDialog("我要叫車")
            "demo_learning" -> openDemoDialog("手機自主學習")
            "demo_family" -> openDemoDialog("家人幫幫我")
            "demo_guide" -> openDemoDialog("醫院方向引導")
            else -> onNavigate(result.targetRoute)
        }
    }

    fun openDemoDialog(title: String) {
        _demoDialogTitle.value = title
        logEvent("示範功能點擊", "使用者點擊了『$title』")
    }

    fun closeDemoDialog() {
        _demoDialogTitle.value = null
    }

    fun closeAllDialogs() {
        voiceManager.stop()
        _showVoiceDialog.value = false
        _demoDialogTitle.value = null
        _voiceState.value = VoiceState.IDLE
    }

    fun updateUserProfile(updated: UserProfile) {
        viewModelScope.launch {
            repository.updateUserProfile(updated)
            logEvent("設定變更", "更新設定: 稱呼=${updated.userName}, 語言=${updated.language}, 深色=${updated.isDarkTheme}")
        }
    }

    fun logEvent(eventType: String, eventDetail: String) {
        viewModelScope.launch {
            repository.logEvent(eventType, eventDetail)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.shutdown()
    }
}