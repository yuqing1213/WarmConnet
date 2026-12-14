package com.example.warmconnet.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class VoiceManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isTtsInitialized = false
    private var speechRecognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var silenceRunnable: Runnable? = null
    private var timeoutRunnable: Runnable? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.TRADITIONAL_CHINESE)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.CHINESE)
            }
            isTtsInitialized = true
        } else {
            Log.e("VoiceManager", "TextToSpeech init failed")
            isTtsInitialized = false
        }
    }

    fun speak(
        text: String,
        language: String = "國語",
        speed: String = "標準",
        onError: ((String) -> Unit)? = null
    ) {
        if (!isTtsInitialized || tts == null) {
            onError?.invoke("裝置目前不支援語音朗讀功能，已轉為純文字顯示")
            return
        }

        val rate = when (speed) {
            "慢速" -> 0.75f
            "快速" -> 1.25f
            else -> 1.0f
        }

        try {
            if (language == "台語") {
                val taiwneseLocale = Locale("zh", "TW")
                tts?.setLanguage(taiwneseLocale)
            } else {
                tts?.setLanguage(Locale.TRADITIONAL_CHINESE)
            }
            tts?.setSpeechRate(rate)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "WarmConnectTTS")
        } catch (e: Exception) {
            Log.e("VoiceManager", "TTS Speak error: ${e.message}")
            onError?.invoke("語音播放發生錯誤")
        }
    }

    fun startListening(
        language: String = "國語",
        onReadyToListen: () -> Unit,
        onPartialResult: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        stopListening()

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.w("VoiceManager", "SpeechRecognizer not available on this device")
            onError("此模擬器未安裝 Google 語音服務，請直接點擊下方常用指令或手動輸入！")
            return
        }

        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == "台語") "zh-TW" else "zh-TW")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }

            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onReadyToListen()
                    silenceRunnable = Runnable {
                        onError("沒有聽到聲音，請對著麥克風大聲說出來或使用下方常用指令！")
                    }
                    handler.postDelayed(silenceRunnable!!, 5000L)

                    timeoutRunnable = Runnable {
                        stopListening()
                        onError("語音辨識逾時，請再試一次或點擊下方指令。")
                    }
                    handler.postDelayed(timeoutRunnable!!, 10000L)
                }

                override fun onBeginningOfSpeech() {
                    silenceRunnable?.let { handler.removeCallbacks(it) }
                }

                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}

                override fun onError(error: Int) {
                    clearTimeouts()
                    val errorMsg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "沒有聽清楚，請再試一次或點擊下方常用指令！"
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "錄音逾時，請重新說一次。"
                        SpeechRecognizer.ERROR_AUDIO -> "麥克風錄音異常。"
                        SpeechRecognizer.ERROR_NETWORK -> "語音辨識需要網路或 Google 語音服務支援。"
                        else -> "語音辨識發生狀況，請使用下方常用指令。"
                    }
                    onError(errorMsg)
                }

                override fun onResults(results: Bundle?) {
                    clearTimeouts()
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val recognizedText = matches?.firstOrNull() ?: ""
                    if (recognizedText.isNotBlank()) {
                        onResult(recognizedText)
                    } else {
                        onError("未收錄到清晰文字，請重新說一次。")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partialText = matches?.firstOrNull() ?: ""
                    if (partialText.isNotBlank()) {
                        onPartialResult(partialText)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            speechRecognizer?.startListening(intent)

        } catch (e: Exception) {
            Log.e("VoiceManager", "Start listening error: ${e.message}")
            clearTimeouts()
            onError("錄音發生問題：${e.message}。請使用下方常用指令。")
        }
    }

    private fun clearTimeouts() {
        silenceRunnable?.let { handler.removeCallbacks(it) }
        timeoutRunnable?.let { handler.removeCallbacks(it) }
        silenceRunnable = null
        timeoutRunnable = null
    }

    fun stopListening() {
        clearTimeouts()
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (_: Exception) {
        }
    }

    fun stop() {
        try {
            stopListening()
            if (tts?.isSpeaking == true) {
                tts?.stop()
            }
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        try {
            stop()
            tts?.shutdown()
            tts = null
            isTtsInitialized = false
        } catch (_: Exception) {
        }
    }
}