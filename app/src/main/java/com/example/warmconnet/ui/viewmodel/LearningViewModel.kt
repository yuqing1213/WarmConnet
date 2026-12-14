package com.example.warmconnet.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warmconnet.data.VoiceManager
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.LearningRecordEntity
import com.example.warmconnet.data.db.PracticeSessionEntity
import com.example.warmconnet.data.repository.ActionType
import com.example.warmconnet.data.repository.InteractiveCourse
import com.example.warmconnet.data.repository.LearningRepository
import com.example.warmconnet.learning.PhoneLesson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LearningViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LearningRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    val courses: List<InteractiveCourse> = repository.getInteractiveCourses()

    val practiceSessions: StateFlow<List<PracticeSessionEntity>> = repository.allPracticeSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val learningRecords: StateFlow<List<LearningRecordEntity>> = repository.allLearningRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedCourse = MutableStateFlow<InteractiveCourse?>(null)
    val selectedCourse: StateFlow<InteractiveCourse?> = _selectedCourse.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _isCourseCompleted = MutableStateFlow(false)
    val isCourseCompleted: StateFlow<Boolean> = _isCourseCompleted.asStateFlow()

    private val _errorPrompt = MutableStateFlow<String?>(null)
    val errorPrompt: StateFlow<String?> = _errorPrompt.asStateFlow()

    private val _hintPrompt = MutableStateFlow<String?>(null)
    val hintPrompt: StateFlow<String?> = _hintPrompt.asStateFlow()

    private val _isHintActive = MutableStateFlow(false)
    val isHintActive: StateFlow<Boolean> = _isHintActive.asStateFlow()

    private val _simulatedChatText = MutableStateFlow("")
    val simulatedChatText: StateFlow<String> = _simulatedChatText.asStateFlow()

    private var sessionStartTime = System.currentTimeMillis()
    private var errorCount = 0
    private var correctCount = 0
    private var hintCount = 0

    fun startCourse(courseId: Long) {
        val course = courses.find { it.id == courseId } ?: courses.first()
        _selectedCourse.value = course
        _currentStepIndex.value = 0
        _isCourseCompleted.value = false
        _errorPrompt.value = null
        _hintPrompt.value = null
        _isHintActive.value = false
        _simulatedChatText.value = ""
        sessionStartTime = System.currentTimeMillis()
        errorCount = 0
        correctCount = 0
        hintCount = 0
    }

    fun validateAction(actionType: ActionType, value: String = "") {
        val course = _selectedCourse.value ?: return
        val currentSteps = course.steps
        val step = currentSteps.getOrNull(_currentStepIndex.value) ?: return

        val cleanInput = value.trim()
        val isActionMatch = (step.expectedAction == actionType)
        val isValueMatch = step.expectedValue.isBlank() ||
                cleanInput.contains(step.expectedValue) ||
                step.expectedValue.contains(cleanInput) ||
                cleanInput == step.expectedValue ||
                actionType == step.expectedAction

        if (isActionMatch || isValueMatch) {
            correctCount++
            _errorPrompt.value = null
            _hintPrompt.value = null
            _isHintActive.value = false

            if (actionType == ActionType.CLICK_CHAT_INPUT || actionType == ActionType.TYPE_MESSAGE) {
                _simulatedChatText.value = if (cleanInput.isNotBlank()) cleanInput else "晚安，您好！"
            }

            if (_currentStepIndex.value < currentSteps.size - 1) {
                _currentStepIndex.value += 1
            } else {
                completeCourse()
            }
        } else {
            errorCount++
            _errorPrompt.value = step.errorFeedback
            voiceManager.speak(step.errorFeedback)
        }
    }

    fun requestHint() {
        val course = _selectedCourse.value ?: return
        val currentSteps = course.steps
        val step = currentSteps.getOrNull(_currentStepIndex.value) ?: return
        hintCount++
        _hintPrompt.value = step.hintText
        _isHintActive.value = true
        voiceManager.speak(step.hintText)
    }

    fun selectContact(name: String) {
        validateAction(ActionType.SELECT_CONTACT, name)
    }

    fun updateChatInput(text: String) {
        _simulatedChatText.value = text
    }

    fun sendMessage() {
        validateAction(ActionType.CLICK_SEND_BTN, "send")
    }

    fun performAction(actionType: ActionType, value: String = "") {
        validateAction(actionType, value)
    }

    fun completeCourse() {
        val course = _selectedCourse.value ?: return
        val currentSteps = course.steps
        val totalSteps = currentSteps.size
        val firstTryCount = (correctCount - errorCount).coerceAtLeast(0)
        val accuracy = if (totalSteps > 0) (firstTryCount.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f) else 1.0f
        val isIndependent = (hintCount == 0 && errorCount == 0)

        _isCourseCompleted.value = true

        viewModelScope.launch {
            repository.saveLearningRecord(
                LearningRecordEntity(
                    courseId = course.id,
                    courseName = course.title,
                    learningMode = "INTERACTIVE",
                    completedAt = System.currentTimeMillis(),
                    correctCount = correctCount,
                    errorCount = errorCount,
                    hintCount = hintCount,
                    firstTryAccuracy = accuracy,
                    isIndependent = isIndependent
                )
            )
            repository.savePracticeSession(
                PracticeSessionEntity(
                    flowId = course.id,
                    completed = true,
                    errorCount = errorCount,
                    startedAt = sessionStartTime,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun recordLessonCompleted(lesson: PhoneLesson, errorCount: Int = 0, hintCount: Int = 0) {
        val (courseId, courseTitle) = when (lesson) {
            PhoneLesson.LINE_TEXT -> 1L to "1. LINE 傳送訊息"
            PhoneLesson.LINE_PHOTO -> 2L to "2. LINE 傳送照片"
            PhoneLesson.LINE_VOICE -> 3L to "3. LINE 傳送語音訊息"
            PhoneLesson.LINE_VIDEO -> 4L to "4. LINE 視訊電話"
            PhoneLesson.HOSPITAL -> 101L to "手機掛號"
            PhoneLesson.TAXI -> 102L to "手機叫車"
            PhoneLesson.FRAUD -> 5L to "5. 防詐騙練習"
            PhoneLesson.QR -> 6L to "6. QR Code 掃描"
            PhoneLesson.PERMISSION -> 7L to "7. 手機權限教學"
            PhoneLesson.CONTACT -> 8L to "8. 新增聯絡人"
            PhoneLesson.MAP -> 9L to "9. 地圖導航"
        }
        val totalSteps = lesson.tasks.size
        val correctCount = totalSteps
        val firstTryCount = (correctCount - errorCount).coerceAtLeast(0)
        val accuracy = if (totalSteps > 0) (firstTryCount.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f) else 1.0f
        val isIndependent = (hintCount == 0 && errorCount == 0)

        viewModelScope.launch {
            repository.saveLearningRecord(
                LearningRecordEntity(
                    courseId = courseId,
                    courseName = courseTitle,
                    learningMode = "INTERACTIVE",
                    completedAt = System.currentTimeMillis(),
                    correctCount = correctCount,
                    errorCount = errorCount,
                    hintCount = hintCount,
                    firstTryAccuracy = accuracy,
                    isIndependent = isIndependent
                )
            )
            repository.savePracticeSession(
                PracticeSessionEntity(
                    flowId = courseId,
                    completed = true,
                    errorCount = errorCount,
                    startedAt = System.currentTimeMillis() - 30000L,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun clearErrorPrompt() {
        _errorPrompt.value = null
        _hintPrompt.value = null
        _isHintActive.value = false
    }

    fun speak(text: String, language: String = "國語", speed: String = "標準") {
        voiceManager.speak(text, language, speed)
    }

    fun stopVoice() {
        voiceManager.stop()
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deletePracticeSession(id)
            repository.deleteLearningRecord(id)
        }
    }

    fun clearAllSessions() {
        viewModelScope.launch {
            repository.clearAllPracticeSessions()
            repository.clearAllLearningRecords()
        }
    }
}
