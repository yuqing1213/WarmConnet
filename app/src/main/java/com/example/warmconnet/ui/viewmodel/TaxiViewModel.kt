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

class TaxiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))
    val voiceManager = VoiceManager(application)

    private val _step = MutableStateFlow(1)
    val step: StateFlow<Int> = _step.asStateFlow()

    private val _pickupLocation = MutableStateFlow("我的家 (暖心路100號)")
    val pickupLocation: StateFlow<String> = _pickupLocation.asStateFlow()

    private val _destination = MutableStateFlow("")
    val destination: StateFlow<String> = _destination.asStateFlow()

    private val _estimatedFare = MutableStateFlow(150)
    val estimatedFare: StateFlow<Int> = _estimatedFare.asStateFlow()

    private val _estimatedWaitMin = MutableStateFlow(5)
    val estimatedWaitMin: StateFlow<Int> = _estimatedWaitMin.asStateFlow()

    fun selectPickup(location: String) {
        _pickupLocation.value = location
        _step.value = 2
    }

    fun selectDestination(dest: String) {
        _destination.value = dest
        _step.value = 3
    }

    fun confirmBooking() {
        _step.value = 4
        viewModelScope.launch {
            repository.logEvent("叫車練習完成", "完成叫車練習: ${_pickupLocation.value} -> ${_destination.value}")
        }
    }

    fun reset() {
        _step.value = 1
        _destination.value = ""
    }

    fun speakGuidance(text: String, language: String, speed: String) {
        voiceManager.speak(text, language, speed)
    }

    fun stopVoice() {
        voiceManager.stop()
    }
}