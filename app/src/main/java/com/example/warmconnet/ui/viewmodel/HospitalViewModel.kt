package com.example.warmconnet.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.warmconnet.data.VoiceManager
import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HospitalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    private val _step = MutableStateFlow(1)
    val step: StateFlow<Int> = _step.asStateFlow()

    private val _selectedHospital = MutableStateFlow("")
    val selectedHospital: StateFlow<String> = _selectedHospital.asStateFlow()

    private val _selectedDept = MutableStateFlow("")
    val selectedDept: StateFlow<String> = _selectedDept.asStateFlow()

    private val _selectedDate = MutableStateFlow("明天上午 09:30")
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    fun selectHospital(hospital: String) {
        _selectedHospital.value = hospital
        _step.value = 2
    }

    fun selectDept(dept: String) {
        _selectedDept.value = dept
        _step.value = 3
    }

    fun confirmRegistration() {
        _step.value = 4
        viewModelScope.launch {
            repository.logEvent("掛號練習完成", "完成掛號練習: ${_selectedHospital.value} - ${_selectedDept.value}")
        }
    }

    fun reset() {
        _step.value = 1
        _selectedHospital.value = ""
        _selectedDept.value = ""
    }

    fun speakGuidance(text: String, language: String, speed: String) {
        voiceManager.speak(text, language, speed)
    }

    fun stopVoice() {
        voiceManager.stop()
    }
}