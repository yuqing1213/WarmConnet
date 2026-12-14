package com.example.warmconnet.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warmconnet.data.VoiceManager
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.PracticeSessionEntity
import com.example.warmconnet.data.repository.AppRepository
import com.example.warmconnet.data.repository.DirectionType
import com.example.warmconnet.data.repository.RouteRepository
import com.example.warmconnet.data.repository.RouteStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DirectionGuideViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    private val _isSelectingLocations = MutableStateFlow(true)
    val isSelectingLocations: StateFlow<Boolean> = _isSelectingLocations.asStateFlow()

    private val _startLocation = MutableStateFlow("")
    val startLocation: StateFlow<String> = _startLocation.asStateFlow()

    private val _destination = MutableStateFlow("")
    val destination: StateFlow<String> = _destination.asStateFlow()

    private val _steps = MutableStateFlow<List<RouteStep>>(emptyList())
    val steps: StateFlow<List<RouteStep>> = _steps.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _showLostDialog = MutableStateFlow(false)
    val showLostDialog: StateFlow<Boolean> = _showLostDialog.asStateFlow()

    private val _isVoicePaused = MutableStateFlow(false)
    val isVoicePaused: StateFlow<Boolean> = _isVoicePaused.asStateFlow()

    private var sessionStartTime = System.currentTimeMillis()
    private var hasSavedSession = false

    fun selectStartLocation(loc: String) {
        _startLocation.value = loc
    }

    fun selectDestination(dest: String) {
        _destination.value = dest
    }

    fun startNavigation(context: Context, vibrationEnabled: Boolean) {
        val start = _startLocation.value
        val dest = _destination.value
        if (start.isBlank() || dest.isBlank() || start == dest) return

        _isSelectingLocations.value = false
        _currentStepIndex.value = 0
        sessionStartTime = System.currentTimeMillis()
        hasSavedSession = false
        _isVoicePaused.value = false

        val generatedSteps = RouteRepository.generateRoute(start, dest)
        _steps.value = generatedSteps

        if (vibrationEnabled && generatedSteps.isNotEmpty()) {
            triggerDirectionVibration(context, generatedSteps.first().directionType)
        }

        viewModelScope.launch {
            repository.logEvent("醫院引導", "開始導航: 從 $start 至 $dest")
        }
    }

    fun nextStep(context: Context, vibrationEnabled: Boolean) {
        val currentList = _steps.value
        if (_currentStepIndex.value < currentList.size - 1) {
            _currentStepIndex.value += 1
            val nextStep = currentList[_currentStepIndex.value]
            if (vibrationEnabled) {
                triggerDirectionVibration(context, nextStep.directionType)
            }
            if (nextStep.directionType == DirectionType.ARRIVED && !hasSavedSession) {
                hasSavedSession = true
                saveSession(completed = true, exitedMidway = false)
            }
        }
    }

    fun previousStep(context: Context, vibrationEnabled: Boolean) {
        val currentList = _steps.value
        if (_currentStepIndex.value > 0) {
            _currentStepIndex.value -= 1
            val prevStep = currentList[_currentStepIndex.value]
            if (vibrationEnabled) {
                triggerDirectionVibration(context, prevStep.directionType)
            }
        }
    }

    fun recalculateFromLostLocation(newStart: String, context: Context, vibrationEnabled: Boolean) {
        _startLocation.value = newStart
        val dest = _destination.value
        if (dest.isNotBlank() && newStart != dest) {
            _steps.value = RouteRepository.generateRoute(newStart, dest)
            _currentStepIndex.value = 0
            _showLostDialog.value = false
            _isVoicePaused.value = false

            if (vibrationEnabled && _steps.value.isNotEmpty()) {
                triggerDirectionVibration(context, _steps.value.first().directionType)
            }

            viewModelScope.launch {
                repository.logEvent("迷路重新定位", "新起點: $newStart, 目的地: $dest")
            }
        }
    }

    fun resetGuide(exitedMidway: Boolean = false) {
        if (!_isSelectingLocations.value && !hasSavedSession && exitedMidway) {
            hasSavedSession = true
            saveSession(completed = false, exitedMidway = true)
        }
        _isSelectingLocations.value = true
        _startLocation.value = ""
        _destination.value = ""
        _currentStepIndex.value = 0
        _steps.value = emptyList()
        _showLostDialog.value = false
        _isVoicePaused.value = false
    }

    fun saveSession(completed: Boolean, exitedMidway: Boolean) {
        val dest = _destination.value
        if (dest.isBlank()) return
        val total = _steps.value.size
        val completedSteps = if (completed) total else _currentStepIndex.value + 1

        viewModelScope.launch {
            val db = AppDatabase.getInstance(getApplication())
            db.practiceSessionDao().insertSession(
                PracticeSessionEntity(
                    flowId = 99L,
                    completed = completed,
                    startedAt = sessionStartTime,
                    completedAt = System.currentTimeMillis(),
                    startLocation = _startLocation.value,
                    destination = dest,
                    totalSteps = total,
                    completedSteps = completedSteps,
                    exitedMidway = exitedMidway
                )
            )
            repository.logEvent("引導紀錄", "儲存醫院引導紀錄: 目標=$dest, 完成=$completed")
        }
    }

    fun openLostDialog() {
        stopVoice()
        _isVoicePaused.value = true
        _showLostDialog.value = true
    }

    fun closeLostDialog() {
        _showLostDialog.value = false
    }

    fun toggleVoicePause() {
        if (_isVoicePaused.value) {
            _isVoicePaused.value = false
        } else {
            stopVoice()
            _isVoicePaused.value = true
        }
    }

    fun speak(text: String, language: String = "國語", speed: String = "標準") {
        if (!_isVoicePaused.value) {
            voiceManager.speak(text, language, speed)
        }
    }

    fun stopVoice() {
        voiceManager.stop()
    }

    fun triggerDirectionVibration(context: Context, type: DirectionType) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (type) {
                    DirectionType.STRAIGHT -> VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE)
                    DirectionType.LEFT -> VibrationEffect.createWaveform(longArrayOf(0, 70, 60, 70), -1)
                    DirectionType.RIGHT -> VibrationEffect.createWaveform(longArrayOf(0, 60, 50, 60, 50, 60), -1)
                    DirectionType.ARRIVED -> VibrationEffect.createOneShot(350, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                when (type) {
                    DirectionType.STRAIGHT -> vibrator?.vibrate(80)
                    DirectionType.LEFT -> vibrator?.vibrate(longArrayOf(0, 70, 60, 70), -1)
                    DirectionType.RIGHT -> vibrator?.vibrate(longArrayOf(0, 60, 50, 60, 50, 60), -1)
                    DirectionType.ARRIVED -> vibrator?.vibrate(350)
                }
            }
        } catch (_: Exception) {
        }
    }
}