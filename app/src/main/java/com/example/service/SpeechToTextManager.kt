package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class WordComparisonResult(
    val displayWord: String,
    val normalizedWord: String,
    val isMatched: Boolean
)

data class PronunciationEvaluation(
    val targetSentence: String,
    val spokenTranscript: String,
    val wordResults: List<WordComparisonResult>,
    val accuracyPercent: Int
)

data class SpeechRecognitionState(
    val isAvailable: Boolean = true,
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val finalTranscript: String = "",
    val rmsDb: Float = 0f,
    val errorMessage: String? = null
)

object PronunciationEvaluator {
    private val punctuationRegex = Regex("[^a-z0-9']")

    fun normalizeWord(raw: String): String =
        raw.lowercase(Locale.US).replace(punctuationRegex, "").trim()

    fun evaluate(targetSentence: String, spokenSentence: String): PronunciationEvaluation {
        val targetTokens = targetSentence.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val spokenNormalized = spokenSentence
            .trim()
            .split(Regex("\\s+"))
            .map { normalizeWord(it) }
            .filter { it.isNotBlank() }

        val remainingSpoken = spokenNormalized.toMutableList()
        val results = targetTokens.map { rawTarget ->
            val normTarget = normalizeWord(rawTarget)
            val matchIndex = remainingSpoken.indexOfFirst { spoken ->
                spoken == normTarget || isClosePhoneticMatch(normTarget, spoken)
            }
            val matched = if (matchIndex >= 0) {
                remainingSpoken.removeAt(matchIndex)
                true
            } else {
                false
            }
            WordComparisonResult(
                displayWord = rawTarget,
                normalizedWord = normTarget,
                isMatched = matched
            )
        }

        val matchedCount = results.count { it.isMatched }
        val accuracy = if (results.isEmpty()) 0 else ((matchedCount.toFloat() / results.size) * 100f).toInt()
        return PronunciationEvaluation(
            targetSentence = targetSentence,
            spokenTranscript = spokenSentence,
            wordResults = results,
            accuracyPercent = accuracy.coerceIn(0, 100)
        )
    }

    private fun isClosePhoneticMatch(target: String, spoken: String): Boolean {
        if (target.isEmpty() || spoken.isEmpty()) return false
        if (target == spoken) return true
        // Allow Levenshtein distance 1 for words >= 5 chars to handle minor STT variance
        if (target.length >= 5 && kotlin.math.abs(target.length - spoken.length) <= 1) {
            return levenshteinDistance(target, spoken) <= 1
        }
        return false
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}

class SpeechToTextManager(context: Context) {
    private val appContext = context.applicationContext
    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow(
        SpeechRecognitionState(
            isAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()

    fun refreshAvailability(): Boolean {
        val available = SpeechRecognizer.isRecognitionAvailable(appContext)
        _state.update { it.copy(isAvailable = available) }
        return available
    }

    fun startListening() {
        if (!refreshAvailability()) {
            _state.update {
                it.copy(
                    isListening = false,
                    errorMessage = "Speech recognition service is not installed on this device."
                )
            }
            return
        }

        stopListening()
        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.update {
                        it.copy(
                            isListening = true,
                            partialTranscript = "",
                            finalTranscript = "",
                            errorMessage = null
                        )
                    }
                }

                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    _state.update { it.copy(rmsDb = rmsdB.coerceIn(0f, 12f)) }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _state.update { it.copy(isListening = false, rmsDb = 0f) }
                }

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Speech service network timeout. Check connection or offline pack."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Tap the mic and speak clearly."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer is busy. Please try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Try again closer to the mic."
                        else -> "Speech recognition error ($error)."
                    }
                    _state.update {
                        it.copy(
                            isListening = false,
                            rmsDb = 0f,
                            errorMessage = message
                        )
                    }
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val bestMatch = matches?.firstOrNull().orEmpty()
                    _state.update {
                        it.copy(
                            isListening = false,
                            rmsDb = 0f,
                            finalTranscript = bestMatch,
                            partialTranscript = bestMatch,
                            errorMessage = if (bestMatch.isBlank()) "No speech captured. Please retry." else null
                        )
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _state.update { it.copy(partialTranscript = partial) }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            _state.update {
                it.copy(isListening = true, errorMessage = null, partialTranscript = "", finalTranscript = "")
            }
            recognizer.startListening(intent)
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isListening = false,
                    errorMessage = e.localizedMessage ?: "Failed to start speech recognizer."
                )
            }
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
            _state.update { it.copy(isListening = false, rmsDb = 0f) }
        }
    }

    fun clearTranscript() {
        _state.update {
            it.copy(partialTranscript = "", finalTranscript = "", errorMessage = null)
        }
    }
}
