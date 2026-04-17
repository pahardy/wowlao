package com.example.wowlao

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class AppState {
    IDLE, LISTENING, TRANSCRIBING, SPEAKING, ERROR
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val transcriber = SpeechTranscriber(application)
    private val speaker = BotSpeaker(application)

    private val _appState = MutableStateFlow(AppState.IDLE)
    val appState: StateFlow<AppState> = _appState

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun onButtonTapped() {
        when (_appState.value) {
            AppState.IDLE -> startListening()
            AppState.LISTENING -> finalizeListening()
            else -> {}
        }
    }

    private fun startListening() {
        _errorMessage.value = null
        _appState.value = AppState.LISTENING

        transcriber.start(
            onResult = { text -> speakText(text) },
            onError = { message ->
                _errorMessage.value = message
                _appState.value = AppState.ERROR
            }
        )
    }

    private fun finalizeListening() {
        _appState.value = AppState.TRANSCRIBING
        transcriber.finalize()
    }

    private fun speakText(text: String) {
        _appState.value = AppState.SPEAKING
        speaker.speak(
            text = text,
            onDone = { _appState.value = AppState.IDLE },
            onError = {
                _errorMessage.value = "Could not speak the text."
                _appState.value = AppState.ERROR
            }
        )
    }

    fun dismissError() {
        _errorMessage.value = null
        _appState.value = AppState.IDLE
    }

    override fun onCleared() {
        transcriber.cancel()
        speaker.release()
        super.onCleared()
    }
}
