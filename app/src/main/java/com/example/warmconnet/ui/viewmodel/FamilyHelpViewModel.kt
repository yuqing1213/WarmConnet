package com.example.warmconnet.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warmconnet.data.VoiceManager
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.FamilyMemberEntity
import com.example.warmconnet.data.db.FamilyVoicePromptEntity
import com.example.warmconnet.data.db.HelpRequestEntity
import com.example.warmconnet.data.repository.AppRepository
import com.example.warmconnet.data.repository.FamilyHelpRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

class FamilyHelpViewModel(application: Application) : AndroidViewModel(application) {

    private val familyRepo = FamilyHelpRepository(AppDatabase.getInstance(application))
    private val appRepo = AppRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    val familyMembers: StateFlow<List<FamilyMemberEntity>> = familyRepo.familyMembers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val helpRequests: StateFlow<List<HelpRequestEntity>> = familyRepo.helpRequests
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val familyVoicePrompts: StateFlow<List<FamilyVoicePromptEntity>> = familyRepo.familyVoicePrompts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedMemberId = MutableStateFlow<Long>(1L)
    val selectedMemberId: StateFlow<Long> = _selectedMemberId.asStateFlow()

    private val _descriptionText = MutableStateFlow("")
    val descriptionText: StateFlow<String> = _descriptionText.asStateFlow()

    private val _audioFilePath = MutableStateFlow<String?>(null)
    val audioFilePath: StateFlow<String?> = _audioFilePath.asStateFlow()

    private val _screenshotPath = MutableStateFlow<String?>(null)
    val screenshotPath: StateFlow<String?> = _screenshotPath.asStateFlow()

    private val _replyText = MutableStateFlow("")
    val replyText: StateFlow<String> = _replyText.asStateFlow()

    private val _replyAudioPath = MutableStateFlow<String?>(null)
    val replyAudioPath: StateFlow<String?> = _replyAudioPath.asStateFlow()

    private val _annotatedScreenshotPath = MutableStateFlow<String?>(null)
    val annotatedScreenshotPath: StateFlow<String?> = _annotatedScreenshotPath.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPlayingAudio = MutableStateFlow(false)
    val isPlayingAudio: StateFlow<Boolean> = _isPlayingAudio.asStateFlow()

    private val _simulationResultNotice = MutableStateFlow<String?>(null)
    val simulationResultNotice: StateFlow<String?> = _simulationResultNotice.asStateFlow()

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            familyRepo.cleanupExpiredRequests(System.currentTimeMillis())
            val db = AppDatabase.getInstance(getApplication())
            if (db.familyMemberDao().getCount() == 0) {
                db.familyMemberDao().insertMember(
                    FamilyMemberEntity(name = "小美", relationship = "女兒", phoneNumber = "0912-345-678", isPrimary = true)
                )
                db.familyMemberDao().insertMember(
                    FamilyMemberEntity(name = "志明", relationship = "兒子", phoneNumber = "0987-654-321", isPrimary = false)
                )
            }
        }
    }

    fun selectMember(memberId: Long) {
        _selectedMemberId.value = memberId
    }

    fun updateDescription(text: String) {
        _descriptionText.value = text
    }

    fun setScreenshotPath(path: String?) {
        _screenshotPath.value = path
    }

    fun updateReplyText(text: String) {
        _replyText.value = text
    }

    fun setAnnotatedScreenshotPath(path: String?) {
        _annotatedScreenshotPath.value = path
    }

    fun startRecording(context: Context, isReply: Boolean = false) {
        try {
            val prefix = if (isReply) "reply_audio" else "help_audio"
            val audioFile = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.3gp")
            if (isReply) {
                _replyAudioPath.value = audioFile.absolutePath
            } else {
                _audioFilePath.value = audioFile.absolutePath
            }

            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(audioFile.absolutePath)
                prepare()
                start()
            }
            _isRecording.value = true
        } catch (e: IOException) {
            Log.e("FamilyHelpVM", "prepare() failed: ${e.message}")
        }
    }

    fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            _isRecording.value = false
        } catch (e: Exception) {
            Log.e("FamilyHelpVM", "stop recording failed: ${e.message}")
            _isRecording.value = false
        }
    }

    fun playAudioPreview(path: String?) {
        val targetPath = path ?: _audioFilePath.value ?: return
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(targetPath)
                prepare()
                start()
                _isPlayingAudio.value = true
                setOnCompletionListener {
                    _isPlayingAudio.value = false
                }
            }
        } catch (e: Exception) {
            Log.e("FamilyHelpVM", "play audio failed: ${e.message}")
            _isPlayingAudio.value = false
        }
    }

    fun stopAudioPreview() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            _isPlayingAudio.value = false
        } catch (_: Exception) {
            _isPlayingAudio.value = false
        }
    }

    fun submitHelpRequest() {
        val memberId = _selectedMemberId.value
        val desc = _descriptionText.value
        val audio = _audioFilePath.value
        val screenshot = _screenshotPath.value

        viewModelScope.launch {
            familyRepo.createHelpRequest(
                HelpRequestEntity(
                    memberId = memberId,
                    description = desc.ifBlank { "長輩發起語音/畫面求助請求" },
                    screenshotPath = screenshot,
                    audioPath = audio,
                    status = "待處理"
                )
            )
            appRepo.logEvent("家人求助", "已建立模擬求助請求")
            _simulationResultNotice.value = "已建立本機模擬求助，尚未傳送至真實聯絡人手機"
        }
    }

    fun submitFamilyReply(requestId: Long) {
        val text = _replyText.value
        val audio = _replyAudioPath.value
        val annotated = _annotatedScreenshotPath.value

        viewModelScope.launch {
            familyRepo.updateRequestReply(
                requestId = requestId,
                replyText = text.ifBlank { "家人已回覆您的求助，請查看說明。" },
                replyAudioPath = audio,
                annotatedScreenshotPath = annotated,
                status = "已回覆"
            )
            appRepo.logEvent("家人回覆", "家人端已回覆求助 ID=$requestId")
            _simulationResultNotice.value = "家人回覆已儲存，狀態已更新為「已回覆」"
        }
    }

    fun saveVoicePrompt(phraseText: String, audioPath: String) {
        viewModelScope.launch {
            familyRepo.insertVoicePrompt(
                FamilyVoicePromptEntity(
                    phraseKey = phraseText,
                    phraseText = phraseText,
                    audioPath = audioPath,
                    context = "ENCOURAGEMENT"
                )
            )
            appRepo.logEvent("家人錄音", "儲存真人語音提示: $phraseText")
            _simulationResultNotice.value = "已成功儲存真人語音提示！"
        }
    }

    fun deleteVoicePrompt(id: Long) {
        viewModelScope.launch {
            familyRepo.deleteVoicePrompt(id)
            appRepo.logEvent("刪除語音", "刪除真人語音 ID=$id")
        }
    }

    fun addFamilyMember(name: String, relationship: String, phone: String) {
        viewModelScope.launch {
            familyRepo.insertFamilyMember(
                FamilyMemberEntity(name = name, relationship = relationship, phoneNumber = phone)
            )
            appRepo.logEvent("新增家屬", "新增家人: $relationship - $name")
        }
    }

    fun deleteFamilyMember(id: Long) {
        viewModelScope.launch {
            familyRepo.deleteFamilyMember(id)
            appRepo.logEvent("刪除家屬", "刪除家人 ID=$id")
        }
    }

    fun clearNotice() {
        _simulationResultNotice.value = null
    }

    fun resetNewRequestForm() {
        _descriptionText.value = ""
        _audioFilePath.value = null
        _screenshotPath.value = null
        _isRecording.value = false
        _isPlayingAudio.value = false
    }

    fun resetReplyForm() {
        _replyText.value = ""
        _replyAudioPath.value = null
        _annotatedScreenshotPath.value = null
        _isRecording.value = false
        _isPlayingAudio.value = false
    }

    fun deleteRequest(id: Long) {
        viewModelScope.launch {
            familyRepo.deleteHelpRequest(id)
            appRepo.logEvent("刪除求助", "刪除求助紀錄 ID=$id")
        }
    }

    fun clearAllRequests() {
        viewModelScope.launch {
            familyRepo.clearAllHelpRequests()
            appRepo.logEvent("清除求助", "清除全部求助紀錄")
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            mediaRecorder?.release()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        voiceManager.shutdown()
    }
}