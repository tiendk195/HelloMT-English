package com.example.service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

data class TtsUiState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val speechRate: Float = 1.0f,
    val activeUtteranceId: String? = null,
    val errorMessage: String? = null
)

class TTSManager(context: Context) {
    private val appContext = context.applicationContext
    private var textToSpeech: TextToSpeech? = null

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    init {
        initializeTts()
    }

    private fun initializeTts() {
        try {
            textToSpeech = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val tts = textToSpeech
                    val langResult = tts?.setLanguage(Locale.US)
                    val isSupported = langResult != TextToSpeech.LANG_MISSING_DATA &&
                        langResult != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!isSupported) {
                        tts?.setLanguage(Locale.ENGLISH)
                    }
                    tts?.setSpeechRate(_state.value.speechRate)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.update {
                                it.copy(isSpeaking = true, activeUtteranceId = utteranceId, errorMessage = null)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.update {
                                it.copy(isSpeaking = false, activeUtteranceId = null)
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.update {
                                it.copy(
                                    isSpeaking = false,
                                    activeUtteranceId = null,
                                    errorMessage = "Audio playback failed."
                                )
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _state.update {
                                it.copy(
                                    isSpeaking = false,
                                    activeUtteranceId = null,
                                    errorMessage = "Audio playback error ($errorCode)."
                                )
                            }
                        }
                    })
                    _state.update { it.copy(isReady = true, errorMessage = null) }
                } else {
                    _state.update {
                        it.copy(
                            isReady = false,
                            errorMessage = "Text-to-Speech engine is unavailable on this device."
                        )
                    }
                }
            }
        } catch (e: Exception) {
            _state.update {
                it.copy(isReady = false, errorMessage = e.localizedMessage ?: "TTS init error")
            }
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.5f, 1.75f)
        _state.update { it.copy(speechRate = clamped) }
        textToSpeech?.setSpeechRate(clamped)
    }

    fun speak(text: String, rateOverride: Float? = null, tag: String? = null) {
        val tts = textToSpeech
        if (tts == null || !_state.value.isReady) {
            _state.update { it.copy(errorMessage = "Audio engine is still initializing.") }
            return
        }
        val effectiveRate = rateOverride ?: _state.value.speechRate
        tts.setSpeechRate(effectiveRate)
        val utteranceId = tag ?: UUID.randomUUID().toString()
        _state.update { it.copy(isSpeaking = true, activeUtteranceId = utteranceId, errorMessage = null) }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun speakNormal(text: String) = speak(text, rateOverride = NORMAL_SPEED)

    fun speakTurtle(text: String) = speak(text, rateOverride = TURTLE_SPEED)

    companion object {
        const val NORMAL_SPEED = 1.0f
        const val TURTLE_SPEED = 0.65f
    }

    fun stop() {
        textToSpeech?.stop()
        _state.update { it.copy(isSpeaking = false, activeUtteranceId = null) }
    }

    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
    }
}
