package com.example.pdfspeaker.presentation


import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.ExoPlayer
import com.example.pdfspeaker.data.models.Gender
import com.example.pdfspeaker.data.models.Voice
import com.example.pdfspeaker.data.models.VoiceType
import com.example.pdfspeaker.domain.tts.TTSProvider
import com.example.pdfspeaker.ui.extension.filterByGender
import com.example.pdfspeaker.ui.extension.filterByLanguage
import com.example.pdfspeaker.ui.extension.filterByVoiceType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TTSViewModel @Inject constructor(
    private val ttsProvider: TTSProvider,
    @ApplicationContext val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TTSUIState())
    val uiState: StateFlow<TTSUIState> = _uiState.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<Voice>>(emptyList())
    private val _selectedVoice = MutableStateFlow<Voice?>(null)
    val selectedVoice = _selectedVoice.asStateFlow()
    private val _playerActions = MutableSharedFlow<PlayerAction>()
    val playerActions = _playerActions.asSharedFlow()
    private val _highlightingState = MutableStateFlow(HighlightingState())
    val highlightingState: StateFlow<HighlightingState> = _highlightingState.asStateFlow()


    val filteredVoices: StateFlow<List<Voice>> = combine(
        _availableVoices,
        _selectedVoice
    ) { voices, selectedType ->
        if (selectedType == null) {
            voices
        } else {
            voices.filter { it.voiceType == selectedType.voiceType }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )


    private val _currentSentence = MutableStateFlow("")
    private val _currentWord = MutableStateFlow("")
    private val _currentWordIndex = MutableStateFlow(-1)

    init {
        ttsProvider.initialize {
            _uiState.update { it.copy(isInitialized = true) }
        }

        viewModelScope.launch {
            _availableVoices.emit(ttsProvider.getAvailableVoice())

            Log.d("TTS ViewModel ", "  Voice Available : ${_availableVoices.value.size}")
        }


        ttsProvider.setOnWordHighlightListener { currentWord, wordIndex, sentence ->
            viewModelScope.launch {

                _highlightingState.update {
                    it.copy(
                        sentence = sentence,
                        currentWord = currentWord,
                        wordIndex = wordIndex
                    )
                }

                // Update UI state with highlighting info
                _uiState.update { state ->
                    state.copy(
                        currentSentence = sentence,
                        currentWord = currentWord,
                        currentWordIndex = wordIndex,
                    )

                }

                Log.d(
                    "TTSViewModel",
                    "Word: $currentWord, Index: $wordIndex, Sentence: ${sentence.take(50)}..."
                )
            }
        }


    }

    fun selectVoice(voice: Voice) {

        viewModelScope.launch {

            if ((selectedVoice.value?.name != voice.name || selectedVoice.value?.languageCodes != voice.languageCodes) && selectedVoice.value != null) {
                resetHighlightingState()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        isPaused = false,
                    )
                }
            }
            _selectedVoice.value = voice

            ttsProvider.setVoice(selectedVoice.value!!)

        }
    }

    fun speakText(text: String) {

        if (_selectedVoice.value == null) {
            Toast.makeText(context, "Please Select the Voice", Toast.LENGTH_SHORT).show()

            return
        }


        // Reset highlighting state

        resetHighlightingState()

        //
        ttsProvider.speak(
            text = text,
            onWordBoundary = { start, end ->
                _uiState.update {
                    it.copy(
                        currentWordStart = start,
                        currentWordEnd = end,
                        isPlaying = true,
                        isPaused = false
                    )
                }
                Log.d("TTSViewModel", "Word Boundary: $start-$end")
            },
            onStart = {
                _uiState.update {
                    it.copy(
                        isPlaying = true,
                        isPaused = false,
                        // Reset old word boundary highlights
                        currentWordStart = -1,
                        currentWordEnd = -1
                    )
                }
                Log.d("TTSViewModel", "Playback started")
            },
            onComplete = {
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        isPaused = false,
                    )
                }

                viewModelScope.launch {
                    delay(1000)
                    resetHighlightingState()
                }
                Log.d("TTSViewModel", "Playback completed")
            }
        )
    }

    fun pause() {

        ttsProvider.pause()
        _uiState.update { it.copy(isPlaying = false, isPaused = true) }
    }

    fun resume() {

        if (_uiState.value.isPaused) {

            ttsProvider.resume()
            _uiState.update { it.copy(isPlaying = true, isPaused = false) }
        }
    }


    fun stop() {
        ttsProvider.stop()
        resetHighlightingState()
        _uiState.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
            )
        }
    }

    private fun resetHighlightingState() {
        _highlightingState.update {
            HighlightingState(
                sentence = "",
                currentWord = "",
                wordIndex = -1
            )
        }
        _uiState.update { state ->
            state.copy(
                currentSentence = "",
                currentWord = "",
                currentWordIndex = -1,
                currentWordStart = -1,
                currentWordEnd = -1
            )
        }
    }


    fun filterByGender(gender: Gender) {
        viewModelScope.launch {
            _availableVoices.value.filterByGender(gender)
        }
    }

    fun filterByVoiceType(voiceType: VoiceType) {
        viewModelScope.launch {
            _availableVoices.value.filterByVoiceType(voiceType)
        }
    }


    fun filterByLanguage(languageCode: String) {
        viewModelScope.launch {
            _availableVoices.value.filterByLanguage(languageCode)
        }
    }

    fun getCurrentHighlightingState(): HighlightingState {
        return HighlightingState(
            sentence = _currentSentence.value,
            currentWord = _currentWord.value,
            wordIndex = _currentWordIndex.value
        )
    }


    override fun onCleared() {
        super.onCleared()
        ttsProvider.release()

    }

}

data class PlayerAction(
    val actionType: ActionType,
    val data: Any? = null,
)

enum class ActionType {
    PLAY, PAUSE, REWIND, FORWARD, PREVIOUS, NEXT
}

// Enhanced UI State with highlighting
data class TTSUIState(
    val isInitialized: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,

    val currentWordStart: Int = -1,
    val currentWordEnd: Int = -1,
    val currentSentence: String = "",
    val currentWord: String = "",
    val currentWordIndex: Int = -1
)

data class HighlightingState(
    val sentence: String = "",
    val currentWord: String = "",
    val wordIndex: Int = -1
)