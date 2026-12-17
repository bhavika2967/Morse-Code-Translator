package com.morsecode.translator.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.morsecode.translator.MorseAudioPlayer
import com.morsecode.translator.MorseCodeTranslator
import com.morsecode.translator.MorseFlashlightController
import com.morsecode.translator.MorseTranslationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class TranslationDirection {
    ENGLISH_TO_MORSE,
    MORSE_TO_ENGLISH
}

data class FeedbackMessage(
    val isError: Boolean,
    val title: String,
    val message: String
)

class MorseTranslatorViewModel(application: Application) : AndroidViewModel(application) {

    private val audioPlayer = MorseAudioPlayer()
    private val flashlightController = MorseFlashlightController(application.applicationContext)
    private var playbackJob: Job? = null

    var direction by mutableStateOf(TranslationDirection.ENGLISH_TO_MORSE)
        private set

    var englishInput by mutableStateOf("")
        private set

    var morseOutput by mutableStateOf("")
        private set

    var morseInput by mutableStateOf("")
        private set

    var englishOutput by mutableStateOf("")
        private set

    var wpm by mutableIntStateOf(15)
        private set

    var useFlashlight by mutableStateOf(false)
        private set

    var isPlaying by mutableStateOf(false)
        private set

    var isSignalLit by mutableStateOf(false)
        private set

    var feedback by mutableStateOf(
        FeedbackMessage(
            isError = false,
            title = "Status",
            message = "Ready. Type English or tap the Morse telegraph key."
        )
    )
        private set

    val isFlashlightAvailable: Boolean
        get() = flashlightController.isAvailable

    fun updateEnglishInput(value: String) {
        englishInput = value
        direction = TranslationDirection.ENGLISH_TO_MORSE
        if (feedback.isError) {
            feedback = FeedbackMessage(false, "Status", "Input updated. Tap Translate to Morse.")
        }
    }

    fun updateMorseInput(value: String) {
        morseInput = value
        direction = TranslationDirection.MORSE_TO_ENGLISH
        if (feedback.isError) {
            feedback = FeedbackMessage(false, "Status", "Input updated. Tap Decode to English.")
        }
    }

    fun appendMorseToken(token: String) {
        val updated = when {
            token == "BACKSPACE" -> morseInput.dropLast(1)
            token == "/" && morseInput.isNotEmpty() && !morseInput.endsWith(" ") -> "$morseInput / "
            token == "/" -> if (morseInput.endsWith("/ ")) morseInput else "$morseInput/ "
            else -> "$morseInput$token"
        }
        updateMorseInput(updated)
    }

    fun switchDirection(newDirection: TranslationDirection) {
        direction = newDirection
    }

    fun updateWpm(newWpm: Int) {
        wpm = newWpm.coerceIn(5, 30)
    }

    fun toggleFlashlight(enabled: Boolean) {
        useFlashlight = enabled && isFlashlightAvailable
    }

    fun translateEnglishToMorse() {
        direction = TranslationDirection.ENGLISH_TO_MORSE
        try {
            morseOutput = MorseCodeTranslator.englishToMorse(englishInput)
            feedback = FeedbackMessage(
                isError = false,
                title = "Status",
                message = "Translated English text to International Morse Code."
            )
        } catch (ex: MorseTranslationException) {
            morseOutput = ""
            feedback = FeedbackMessage(
                isError = true,
                title = "Input Notice",
                message = ex.message ?: "Unable to translate input."
            )
        }
    }

    fun decodeMorseToEnglish() {
        direction = TranslationDirection.MORSE_TO_ENGLISH
        try {
            englishOutput = MorseCodeTranslator.morseToEnglish(morseInput)
            feedback = FeedbackMessage(
                isError = false,
                title = "Status",
                message = "Decoded Morse code into English text."
            )
        } catch (ex: MorseTranslationException) {
            englishOutput = ""
            feedback = FeedbackMessage(
                isError = true,
                title = "Input Notice",
                message = ex.message ?: "Unable to decode Morse input."
            )
        }
    }

    fun swapPanels() {
        if (direction == TranslationDirection.ENGLISH_TO_MORSE) {
            if (englishInput.isBlank() && morseOutput.isBlank()) {
                direction = TranslationDirection.MORSE_TO_ENGLISH
                feedback = FeedbackMessage(false, "Status", "Switched to Morse to English.")
                return
            }
            morseInput = morseOutput
            englishOutput = englishInput.trim().uppercase()
            direction = TranslationDirection.MORSE_TO_ENGLISH
            feedback = FeedbackMessage(false, "Status", "Swapped output into Morse input.")
        } else {
            if (morseInput.isBlank() && englishOutput.isBlank()) {
                direction = TranslationDirection.ENGLISH_TO_MORSE
                feedback = FeedbackMessage(false, "Status", "Switched to English to Morse.")
                return
            }
            englishInput = englishOutput
            morseOutput = morseInput.trim()
            direction = TranslationDirection.ENGLISH_TO_MORSE
            feedback = FeedbackMessage(false, "Status", "Swapped output into English input.")
        }
    }

    fun clearAll() {
        stopPlayback()
        englishInput = ""
        morseOutput = ""
        morseInput = ""
        englishOutput = ""
        feedback = FeedbackMessage(false, "Status", "Cleared all input and output fields.")
    }

    fun resetAll() {
        clearAll()
        direction = TranslationDirection.ENGLISH_TO_MORSE
        wpm = 15
        feedback = FeedbackMessage(false, "Status", "Application reset to initial state.")
    }

    fun activeCopyableOutput(): String {
        val primary = if (direction == TranslationDirection.ENGLISH_TO_MORSE) morseOutput else englishOutput
        if (primary.isNotBlank()) return primary
        return if (direction == TranslationDirection.ENGLISH_TO_MORSE) englishOutput else morseOutput
    }

    fun activePlayableMorse(): String {
        return when (direction) {
            TranslationDirection.ENGLISH_TO_MORSE -> morseOutput
            TranslationDirection.MORSE_TO_ENGLISH -> morseInput
        }
    }

    fun togglePlayback() {
        if (isPlaying) {
            stopPlayback()
            return
        }
        val code = activePlayableMorse().trim()
        if (code.isBlank()) {
            feedback = FeedbackMessage(
                isError = true,
                title = "Input Notice",
                message = "Translate text or enter Morse symbols before playing audio."
            )
            return
        }

        isPlaying = true
        playbackJob = viewModelScope.launch {
            try {
                audioPlayer.playMorse(
                    morseCode = code,
                    wpm = wpm,
                    onSignalState = { active, _ -> isSignalLit = active },
                    onFlashPulse = { active ->
                        if (useFlashlight) {
                            flashlightController.setTorch(active)
                        }
                    }
                )
            } finally {
                flashlightController.setTorch(false)
                isSignalLit = false
                isPlaying = false
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        flashlightController.setTorch(false)
        isSignalLit = false
        isPlaying = false
    }

    override fun onCleared() {
        stopPlayback()
        super.onCleared()
    }
}
