package com.example.pdfspeaker.domain.tts

import com.example.pdfspeaker.data.models.Voice

interface TTSProvider {

    fun initialize(onInitialized: () -> Unit)
    fun speak(
        text: String,
        onWordBoundary: (Int, Int) -> Unit,
        onStart: () -> Unit,
        onComplete: () -> Unit
    )
    fun setVoice(voice: Voice)
    suspend fun getAvailableVoice(): List<Voice>
    suspend fun sendTTSRequest(text: String)
    fun stop()
    fun pause()
    fun resume()
    fun isPlaying(): Boolean
    fun isPaused(): Boolean
    fun release()

    // Add this method for word highlighting
    fun setOnWordHighlightListener(listener: (currentWord: String, wordIndex: Int, sentence: String) -> Unit)
}