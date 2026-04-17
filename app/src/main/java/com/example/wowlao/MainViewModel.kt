package com.example.wowlao

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class AppState {
    IDLE, LISTENING, TRANSCRIBING, TRANSLATING, SPEAKING, ERROR
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val transcriber = SpeechTranscriber(application)
    private val translator = Translator()
    private val speaker = LaoSpeaker(application)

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
            onResult = { englishText -> translateAndSpeak(englishText) },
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

    private fun translateAndSpeak(englishText: String) {
        viewModelScope.launch {
            try {
                _appState.value = AppState.TRANSLATING
                val laoText = translator.translate(englishText)

                _appState.value = AppState.SPEAKING
                speaker.speak(laoText)

                _appState.value = AppState.IDLE
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Something went wrong."
                _appState.value = AppState.ERROR
            }
        }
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
