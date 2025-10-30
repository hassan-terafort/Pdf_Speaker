package com.example.pdfspeaker.data.tts

import android.content.Context
import android.database.sqlite.SQLiteException
import android.util.Base64
import android.util.Log
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.pdfspeaker.data.local.CacheDao
import com.example.pdfspeaker.data.models.AudioConfig
import com.example.pdfspeaker.data.models.Gender
import com.example.pdfspeaker.data.models.Input
import com.example.pdfspeaker.data.models.TTSRequest
import com.example.pdfspeaker.data.models.RequestVoice
import com.example.pdfspeaker.data.models.Voice
import com.example.pdfspeaker.data.models.VoiceType
import com.example.pdfspeaker.data.remote.CloudTTSApi
import com.example.pdfspeaker.domain.tts.TTSProvider
import com.example.pdfspeaker.ui.extension.detectVoiceType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.first
import kotlin.collections.isNotEmpty


@Singleton
class TTSProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cloudTTSApi: CloudTTSApi,
    private val cacheDao: CacheDao
) : TTSProvider {

    private var exoPlayer: ExoPlayer? = null
    private var selectedVoice: Voice? = null

    // playback state
    private var isPausedState = false
    private var originalText: String = ""

    // Word highlighting variables
    private var currentSentences: List<String> = emptyList()
    private var currentSentenceIndex = 0
    private var currentWordIndex = -1
    private var currentWords: List<String> = emptyList()
    private var currentSentence: String = ""
    private var updateJob: Job? = null

    //Cache Management
    companion object {
        private const val MAX_CACHE_SIZE = 100 // Adjust based on your needs
    }

    private val audioCache = mutableMapOf<String, File>()

    private var sentenceTimings =
        mutableListOf<Pair<Long, Long>>() // startMs, endMs for each sentence

    private var useFullAudioMode = false
    private var currentPlayingFile: File? = null

    // Callback blocks
    private var onWordBoundaryCallback: ((Int, Int) -> Unit)? = null
    private var onCompleteCallback: (() -> Unit)? = null
    private var onStartCallback: (() -> Unit)? = null
    private var onWordHighlightCallback: ((String, Int, String) -> Unit)? = null

    private var isPlaybackActive = false


    override fun initialize(onInitialized: () -> Unit) {


        exoPlayer = ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {

                override fun onPlaybackStateChanged(playbackState: Int) {

                    when (playbackState) {
                        Player.STATE_ENDED -> {
                            Log.d("TTSProvider", "Playback ended")

                            if (useFullAudioMode) {
                                handleFullAudioCompletion()
                            } else {
                                handleSentenceCompletion()
                            }
                        }

                        Player.STATE_READY -> {
                            Log.d("TTSProvider", "Player ready")
                            // Don't start here, wait for explicit play command
                        }

                        Player.STATE_BUFFERING -> {
                            Log.d("TTSProvider", "Player buffering")
                        }

                        Player.STATE_IDLE -> {
                            Log.d("TTSProvider", "Player idle")
                        }
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    Log.d("TTSProvider", "IsPlaying changed: $isPlaying")
                    if (isPlaying && !isPausedState) {
                        onStartCallback?.invoke()

                        if (useFullAudioMode && currentSentenceIndex < currentSentences.size) {
                            currentWords.takeIf { it.isNotEmpty() }?.let { words ->
                                currentSentence.takeIf { it.isNotEmpty() }?.let { sentence ->
                                    val sentenceDuration = getCurrentSentenceDuration()

                                    startWordTracking(words, sentence, sentenceDuration)
                                }
                            }
                        } else {
                            currentWords.takeIf { it.isNotEmpty() }?.let { words ->
                                currentSentence.takeIf { it.isNotEmpty() }?.let { sentence ->
                                    startWordTracking(words, sentence)
                                }
                            }

                        }

                    } else if (!isPlaying && !isPausedState && exoPlayer?.playbackState == Player.STATE_ENDED) {
                        Log.d("TTSProvider", "Playback naturally ended, handled by STATE_ENDED")

                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    super.onPlayerError(error)

                    Log.e("TTSProvider", "ExoPlayer error: ${error.message}")
                    // Handle error and move to next sentence

                    if (useFullAudioMode) {
                        useFullAudioMode = false
                        Log.w("TTSProvider", "Falling back to sentence-by-sentence mode")
                        CoroutineScope(Dispatchers.IO).launch {
                            speakWithWordHighlighting(originalText)
                        }
                    } else {
                        currentSentenceIndex++


                        if (currentSentenceIndex < currentSentences.size) {
                            CoroutineScope(Dispatchers.IO).launch {
                                speakWithWordHighlighting(originalText)
                            }
                        } else {
                            onCompleteCallback?.invoke()
                            cleanupHighlighting()
                        }

                    }
                }
            })
        }
        onInitialized()
    }

    override fun setVoice(voice: Voice) {

        if ((selectedVoice?.name != voice.name || selectedVoice?.languageCodes != voice.languageCodes) && selectedVoice != null) {
            stop()
            clearVoiceSpecificCache()
        }
        selectedVoice = voice

    }

    private fun clearVoiceSpecificCache() {
        // Delete all cached audio files
        audioCache.values.forEach { file ->
            try {
                if (file.exists()) {
                    file.delete()
                    Log.d("TTSEngine", "Deleted cached audio: ${file.name}")
                }
            } catch (e: Exception) {
                Log.e("TTSEngine", "Error deleting cached audio ${file.name}: ${e.message}")
            }
        }
        audioCache.clear()

        // Also delete current playing file if it exists and isn't already in cache
        currentPlayingFile?.takeIf { !audioCache.values.contains(it) }?.delete()
        currentPlayingFile = null
    }


    override fun speak(
        text: String,
        onWordBoundary: (Int, Int) -> Unit,
        onStart: () -> Unit,
        onComplete: () -> Unit
    ) {

         stop()
        onWordBoundaryCallback = onWordBoundary

        onCompleteCallback = onComplete
        onStartCallback = onStart

        val isFirstTimeSpeak = originalText.isEmpty() || originalText != text

        if (isFirstTimeSpeak) {

            Log.d("TTSEngine", "First time speaking - resetting state")
            originalText = text
            isPausedState = false
            isPlaybackActive = true
            useFullAudioMode = true
            // Initialize word highlighting
            currentSentences = splitIntoSentences(text)
            currentSentenceIndex = 0
            currentWordIndex = -1
            currentWords = emptyList()
            currentSentence = ""


            // Try cached full audio first, otherwise fetch new

            CoroutineScope(Dispatchers.IO).launch {

                val cachedFile = getCachedAudio(text)
                if (cachedFile != null) {
                    Log.d("TTSEngine", "Using cached full audio")
                    currentPlayingFile = cachedFile
                    estimateSentenceTimings(text)
                    playCurrentSentence()
                } else {
                    try {
                        val success = fetchFullAudio(text)
                        if (success) {
                            Log.d("TTSEngine", "Full audio fetched successfully")
                            playCurrentSentence()
                        } else {
                            // Fallback to sentence-by-sentence
                            useFullAudioMode = false
                            Log.w("TTSEngine", "Falling back to sentence-by-sentence")
                            speakWithWordHighlighting(text)
                        }
                    } catch (e: Exception) {
                        Log.e("TTSEngine", "Error in full audio mode, falling back", e)
                        useFullAudioMode = false
                        speakWithWordHighlighting(text)
                    }
                }

            }
        } else {
            // Resume playback
//            resetForReplay()
            Log.d("TTSEngine", "Replaying same text")
            // Just reset position and play
            currentSentenceIndex = 0
            currentWordIndex = -1
            playCurrentSentence()

        }


    }

    //Helper functions

    private suspend fun fetchFullAudio(text: String): Boolean {


        return try {
            val voice = selectedVoice?.let {

                if (it.voiceType == VoiceType.CHIRP3_HD) {
                    RequestVoice(
                        languageCode = selectedVoice!!.languageCodes?.first() ?: "en",
                        ssmlGender = selectedVoice!!.ssmlGender,
                        name = "${it.languageCodes?.first()}-Chirp3-HD-${it.name}"
                    )
                } else {
                    RequestVoice(
                        languageCode = selectedVoice!!.languageCodes?.first() ?: "en",
                        ssmlGender = selectedVoice!!.ssmlGender,
                        name = it.name,
                    )
                }
            } ?: return false


            val ttsRequest = TTSRequest(
                input = Input(text = text),
                voice = voice,
                audioConfig = AudioConfig()
            )

            ///Requesting a text for tts
            val response = withContext(Dispatchers.IO) {
                cloudTTSApi.synthesizeSpeech(request = ttsRequest)
            }

            val audioBytes = Base64.decode(
                response.audioContent,
                Base64.DEFAULT
            ) //decode it into bytes-Array


            // Write to a temporary MP3 file
            val tempFile = File.createTempFile("tts_output", ".mp3", context.cacheDir)
            FileOutputStream(tempFile).use {
                it.write(audioBytes) ///pasting the bytes-array content of audio to temporary file
            }
            currentPlayingFile = tempFile

            estimateSentenceTimings(text, tempFile) //changes 1
            cacheAudioFile(text, tempFile)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("TTSEngine", "Failed to fetch full audio: ${e.message}")

            false
        }
    }

    private suspend fun analyzeAudioDuration(audioFile: File): Long {
        return withContext(Dispatchers.IO) {
            try {
                val mediaItem = MediaItem.fromUri(audioFile.toUri())
                var duration = 0L

                // Use a temporary ExoPlayer to get duration without interfering with playback
                val tempPlayer = ExoPlayer.Builder(context).build()
                try {
                    tempPlayer.setMediaItem(mediaItem)
                    tempPlayer.prepare()

                    // Wait for duration to be available
                    var retries = 0
                    while (tempPlayer.duration <= 0 && retries < 100 && isActive) {
                        delay(10)
                        retries++
                    }

                    duration = tempPlayer.duration
                    Log.d("TTSEngine", "Actual audio duration: ${duration}ms")
                } finally {
                    tempPlayer.release()
                }

                duration
            } catch (e: Exception) {
                Log.e("TTSEngine", "Error analyzing audio duration: ${e.message}")
                0L
            }
        }
    }

    private suspend fun estimateSentenceTimings(text: String, audioFile: File? = null) {
        sentenceTimings.clear()
        val sentences = splitIntoSentences(text)

        // Get actual duration if audio file is available
        val totalDuration = if (audioFile != null && audioFile.exists()) {
            analyzeAudioDuration(audioFile)
        } else {
            0L
        }

        if (totalDuration > 0) {
            // Use actual duration for precise timing
            estimateWithActualDuration(sentences, totalDuration)
        } else {
            // Fallback to estimation
            estimateWithFallback(sentences)
        }
    }

    private fun estimateWithActualDuration(sentences: List<String>, totalDuration: Long) {
        var currentPos = 0L

        // Calculate total characters for proportional distribution
        val totalChars = sentences.sumOf { it.length }

        sentences.forEach { sentence ->
            val ratio = sentence.length.toFloat() / totalChars
            val duration = (totalDuration * ratio).toLong().coerceAtLeast(100L)

            val startMs = currentPos
            val endMs = currentPos + duration

            sentenceTimings.add(Pair(startMs, endMs))
            currentPos = endMs
        }

        // Adjust last sentence to match total duration exactly
        if (sentenceTimings.isNotEmpty()) {
            val lastTiming = sentenceTimings.last()
            sentenceTimings[sentenceTimings.size - 1] = Pair(lastTiming.first, totalDuration)
        }

        Log.d(
            "TTSEngine",
            "Using ACTUAL duration: ${totalDuration}ms for ${sentences.size} sentences"
        )
    }

    private fun estimateWithFallback(sentences: List<String>) {
        var currentPos = 0L

        sentences.forEach { sentence ->
            val wordCount = sentence.split(" ").size
            val charCount = sentence.length

            // Conservative estimation (can be adjusted based on your needs)
            val duration = (500L + (wordCount * 250L) + (charCount * 12L)).coerceAtLeast(200L)

            val startMs = currentPos
            val endMs = currentPos + duration

            sentenceTimings.add(Pair(startMs, endMs))
            currentPos = endMs
        }

        Log.d("TTSEngine", "Using ESTIMATED timing for ${sentences.size} sentences")
    }

    private fun getCurrentSentenceDuration(): Long {
        return if (currentSentenceIndex < sentenceTimings.size) {
            val (start, end) = sentenceTimings[currentSentenceIndex]
            end - start
        } else {
            0L
        }
    }

    private fun cacheAudioFile(text: String, tempFile: File) {

        if (audioCache.size >= MAX_CACHE_SIZE) {

            //remove the oldest entry
            val oldestKey = audioCache.keys.firstOrNull()
            oldestKey?.let {
                audioCache[it]?.delete()
                audioCache.remove(it)
            }
        }

        audioCache[text] = tempFile

    }

    private fun getCachedAudio(text: String): File? {
        return audioCache[text]?.takeIf { it.exists() }
    }

    private fun playCurrentSentence() {
        if (currentSentenceIndex >= currentSentences.size) {
            onCompleteCallback?.invoke()
            cleanupHighlighting()
            return
        }

        val sentence = currentSentences[currentSentenceIndex]
        val words = sentence.split(" ").filter { it.isNotBlank() }

        if (words.isEmpty()) {
            currentSentenceIndex++
            playCurrentSentence()
            return
        }

        currentSentence = sentence
        currentWords = words

        if (useFullAudioMode && currentPlayingFile != null && currentPlayingFile!!.exists()) {

            // For cached files, re-analyze timing if needed
//            playSentenceFromFullAudio(words)
            CoroutineScope(Dispatchers.IO).launch {
                if (sentenceTimings.isEmpty()) {
                    estimateSentenceTimings(originalText, currentPlayingFile)
                }
                withContext(Dispatchers.Main) {
                    playSentenceFromFullAudio(words)
                }
            }
        } else {

            // Fallback to individual sentence request
            useFullAudioMode = false
            CoroutineScope(Dispatchers.IO).launch {
                speakWithWordHighlighting(originalText)
            }
        }
    }

    private fun playSentenceFromFullAudio(words: List<String>) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                if (currentSentenceIndex < sentenceTimings.size) {
                    val (startMs, endMs) = sentenceTimings[currentSentenceIndex]

                    val mediaItem = MediaItem.fromUri(currentPlayingFile!!.toUri())
                    exoPlayer?.setMediaItem(mediaItem)
                    exoPlayer?.prepare()

                    // Set playback position for this sentence
                    exoPlayer?.seekTo(startMs)

                    Log.d(
                        "TTSEngine",
                        "Playing sentence $currentSentenceIndex from $startMs to $endMs"
                    )

                    exoPlayer?.playWhenReady = true

                } else {
                    Log.e("TTSEngine", "Sentence index out of bounds for timings")
                    useFullAudioMode = false
                    CoroutineScope(Dispatchers.IO).launch {
                        speakWithWordHighlighting(originalText)
                    }
                }
            } catch (e: Exception) {
                Log.e("TTSEngine", "Error playing from full audio", e)
                useFullAudioMode = false
                CoroutineScope(Dispatchers.IO).launch {
                    speakWithWordHighlighting(originalText)
                }
            }
        }
    }


    private suspend fun speakWithWordHighlighting(text: String) {

        if (currentSentenceIndex >= currentSentences.size) {  // All sentences completed
            onCompleteCallback?.invoke()
            cleanupHighlighting()
            return
        }

        val sentence = currentSentences[currentSentenceIndex] //getting the current sentence
        val words = sentence.split(" ")
            .filter { it.isNotBlank() } //getting the list of words in a single sentences

        if (words.isEmpty()) { ///if words not present just return the flow
            currentSentenceIndex++
            speakWithWordHighlighting(text)
            return
        }

        currentSentence = sentence //assign to the global currentSentence so to track
        currentWords = words   //assign to the global currentWords so to track

        try {
            // Notify about new sentence (light highlight)
            onWordHighlightCallback?.invoke(
                "",
                -1,
                sentence
            ) //again resetting the currentWordIndex State to -1
//            onStartCallback?.invoke()

            //setting the voice based on type
            val voice = selectedVoice?.let {

                if (it.voiceType == VoiceType.CHIRP3_HD) {
                    RequestVoice(
                        languageCode = selectedVoice!!.languageCodes?.first() ?: "en",
                        ssmlGender = selectedVoice!!.ssmlGender,
                        name = "${it.languageCodes?.first()}-Chirp3-HD-${it.name}"
                    )
                } else {
                    RequestVoice(
                        languageCode = selectedVoice!!.languageCodes?.first() ?: "en",
                        ssmlGender = selectedVoice!!.ssmlGender,
                        name = it.name,
                    )

                }
            }


            if (voice != null) {
                val ttsRequest = TTSRequest(
                    input = Input(text = sentence),
                    voice = voice,
                    audioConfig = AudioConfig()
                )

                ///Requesting a text for tts
                val response = withContext(Dispatchers.IO) {
                    cloudTTSApi.synthesizeSpeech(request = ttsRequest)
                }

                val audioBytes = Base64.decode(
                    response.audioContent,
                    Base64.DEFAULT
                ) //decode it into bytes-Array


                // Write to a temporary MP3 file
                val tempFile = File.createTempFile("tts_output", ".mp3", context.cacheDir)
                FileOutputStream(tempFile).use {
                    it.write(audioBytes) ///pasting the bytes-array content of audio to temporary file
                }
                currentPlayingFile = tempFile
                // Play using MediaPlayer with word tracking
                playWithWordHighlighting(tempFile, words)
                Log.d("TTS_CLOUD_Api", "Success")
            } else {
                return
            }


        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("TTS_CLOUD_Api", "${e.localizedMessage}")
            currentSentenceIndex++
            speakWithWordHighlighting(text)
        }
    }


    private fun playWithWordHighlighting(tempFile: File, words: List<String>) {

        Log.d("TTSProvider", "playWithWordHighlighting called")

        CoroutineScope(Dispatchers.Main).launch {
            try {

                val mediaItem = MediaItem.fromUri(tempFile.toUri())
                exoPlayer?.setMediaItem(mediaItem)
                exoPlayer?.prepare()

                exoPlayer?.playWhenReady = true

//                startWordTracking(words, sentence)
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }

    }

    private fun startWordTracking(
        words: List<String>,
        sentence: String,
        sentenceDuration: Long = 0
    ) {
        updateJob?.cancel()

        updateJob = CoroutineScope(Dispatchers.Main).launch {
            var lastIndex = -1

            var adjustmentFactor = 1.0f // For real-time adjustment //changes 2


            while (isActive && exoPlayer?.isPlaying == true && !isPausedState) {

                try {

                    if (useFullAudioMode && sentenceDuration > 0) {
                        // Full audio mode tracking
                        val currentPos = exoPlayer?.currentPosition ?: 0L
                        val sentenceStart =
                            sentenceTimings.getOrNull(currentSentenceIndex)?.first ?: 0L
                        val relativePos = (currentPos - sentenceStart).coerceAtLeast(0)

                        if (words.isNotEmpty()) {

                            val adjustedDuration = (sentenceDuration * adjustmentFactor).toLong()


//                            val progress = relativePos.toFloat() / sentenceDuration
                            val progress = relativePos.toFloat() / adjustedDuration
                            val newIndex =
                                (progress * words.size).toInt().coerceIn(0, words.size - 1)

                            if (newIndex != lastIndex) {
                                lastIndex = newIndex
                                currentWordIndex = newIndex
                                val currentWord = words[newIndex]

                                onWordHighlightCallback?.invoke(currentWord, newIndex, sentence)

                                val wordStart = findWordStartInSentence(sentence, newIndex)
                                val wordEnd = findWordEndInSentence(sentence, newIndex)
                                onWordBoundaryCallback?.invoke(wordStart, wordEnd)
                            }


                            ///c
                            val expectedProgress = relativePos.toFloat() / sentenceDuration
                            val actualProgress = newIndex.toFloat() / words.size


                            if (actualProgress < expectedProgress - 0.1f) {
                                // Falling behind, speed up highlighting
                                adjustmentFactor = 0.9f
                            } else if (actualProgress > expectedProgress + 0.1f) {
                                // Getting ahead, slow down
                                adjustmentFactor = 1.1f
                            } else {
                                adjustmentFactor = 1.0f
                            }


                        }

                        // Check if we've reached the end of current sentence
                        if (relativePos >= sentenceDuration * 0.99) {
                            handleFullAudioSentenceCompletion()
                            break
                        }

                    } else {
                        // Fallback mode tracking

                        val currentPos = exoPlayer?.currentPosition?.toFloat() ?: 0f
                        val totalDuration = exoPlayer?.duration?.toFloat() ?: 0f

                        if (totalDuration > 0 && words.isNotEmpty()) {
                            val progress = currentPos / totalDuration
                            val newIndex =
                                (progress * words.size).toInt().coerceIn(0, words.size - 1)


                            if (newIndex != lastIndex) {
                                lastIndex = newIndex
                                currentWordIndex = newIndex
                                val currentWord = words[newIndex]

                                // Notify about current word (bold highlight)
                                onWordHighlightCallback?.invoke(currentWord, newIndex, sentence)

                                // Also call the original word boundary callback
                                val wordStart = findWordStartInSentence(sentence, newIndex)
                                val wordEnd = findWordEndInSentence(sentence, newIndex)
                                onWordBoundaryCallback?.invoke(wordStart, wordEnd)
                            }
                        }
                    }
                    delay(35) // Update every 35ms
                } catch (e: Exception) {
                    Log.e("WordTracking", "Error in word tracking: ${e.message}")
                    break
                }
            }
        }
    }

    private fun handleFullAudioSentenceCompletion() {
        Log.d("TTSEngine", "Sentence completed in full audio mode")
        currentSentenceIndex++
        currentWordIndex = -1

        onWordHighlightCallback?.invoke("", -1, "")

        if (currentSentenceIndex < currentSentences.size) {
            playCurrentSentence()
        } else {
            onCompleteCallback?.invoke()
            cleanupHighlighting()
        }
    }

    private fun handleFullAudioCompletion() {
        Log.d("TTSEngine", "Full audio playback completed")
        onCompleteCallback?.invoke()
        resetForReplay()

    }

    private fun resetForReplay() {
        // Only reset playback position, keep text for replay
        currentSentenceIndex = 0
        currentWordIndex = -1
        currentSentence = ""
        currentWords = emptyList()
        isPausedState = false
        exoPlayer?.stop()
        updateJob?.cancel()
        updateJob = null
    }


    private fun handleSentenceCompletion() {
        currentSentenceIndex++ ///move to next sentence
        currentWordIndex = -1 //resetting the state of current word of next sentence

        // Notify sentence completion
        onWordHighlightCallback?.invoke("", -1, "") ///current word index is-reset

        if (currentSentenceIndex < currentSentences.size) { //checking the sentence we are buffering it is lower than the total-size of all the list of sentences
            // Play next sentence
            CoroutineScope(Dispatchers.IO).launch {
                speakWithWordHighlighting(originalText)
            }
        } else {
            // All sentences completed
            onCompleteCallback?.invoke()

//            cleanupHighlighting()
            resetForReplay()
        }
    }


    override fun setOnWordHighlightListener(listener: (currentWord: String, wordIndex: Int, sentence: String) -> Unit) {
        onWordHighlightCallback = listener
    }

    private fun splitIntoSentences(text: String): List<String> {
        return text.split("(?<=[.!?])\\s+".toRegex()).filter { it.isNotBlank() }
    }


    private fun cleanupHighlighting() {
        updateJob?.cancel()

        // Only delete if it's not a cached file
        currentPlayingFile?.takeIf { !audioCache.values.contains(it) }?.delete()

        currentPlayingFile = null

        currentSentences = emptyList()
        currentSentenceIndex = 0
        currentWordIndex = -1
        currentWords = emptyList()
        currentSentence = ""
        sentenceTimings.clear()
        // Reset to full audio mode for next speak call
        useFullAudioMode = true
    }

    override suspend fun getAvailableVoice(): List<Voice> {
        // ... keep your existing implementation
        return try {
            val cacheVoices = cacheDao.getCache().first()

            if (cacheVoices.isNotEmpty()) {
                Log.d("TTS-ProviderImpl", "Returning Cache Voices: ${cacheVoices.size}")
                return cacheVoices
            }

            val response = cloudTTSApi.getAvailableVoices()

            if (response.voices.isEmpty()) {
                Log.w("TTS-ProviderImpl", "Empty voices list from API")
                return emptyList()
            }

            val voices = response.voices.mapNotNull { voiceData ->
                try {
                    Voice(
                        name = voiceData.name ?: "",
                        languageCodes = voiceData.languageCodes ?: emptyList(),
                        ssmlGender = try {
                            Gender.valueOf(voiceData.ssmlGender ?: "UNSECIFIED")
                        } catch (e: IllegalArgumentException) {
                            Gender.UNSPECIFIED
                        },
                        naturalSampleRateHertz = voiceData.naturalSampleRateHertz ?: 0,
                        voiceType = voiceData.detectVoiceType()
                    )
                } catch (e: Exception) {
                    Log.e("TTS-ProviderImpl", "Error mapping voice: ${voiceData.name}", e)
                    null
                }
            }

            val filterVoices = voices.filter {
                it.voiceType in setOf(VoiceType.STANDARD, VoiceType.CHIRP3_HD)
            }

            try {
                cacheDao.clearCache()
                cacheDao.insertCache(filterVoices)
                Log.d("TTS-ProviderImpl", "Cached ${filterVoices.size} filtered voices")
            } catch (e: Exception) {
                Log.e("TTS-ProviderImpl", "Failed to cache voices", e)
            }

            filterVoices

        } catch (e: IOException) {
            Log.e("TTS-ProviderImpl", "Network error fetching voices", e)
            emptyList()
        } catch (e: SQLiteException) {
            Log.e("TTS-ProviderImpl", "Database error", e)
            emptyList()
        } catch (e: Exception) {
            Log.e("TTS-ProviderImpl", "Unexpected error: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun sendTTSRequest(text: String) {
        // This is now handled by speakWithWordHighlighting
        speakWithWordHighlighting(text)
    }

    override fun stop() {
        Log.d("TTSEngine", "Stop called")
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        isPausedState = false
        isPlaybackActive = false

        originalText = ""
        // Clear callbacks to prevent them from firing after stop
        onWordBoundaryCallback = null
        onCompleteCallback = null
        onStartCallback = null
        cleanupHighlighting()
        resetForReplay()
//        onWordBoundaryCallback?.invoke(-1, -1)
//        onWordHighlightCallback?.invoke("", -1, "")
        Log.d("TTSEngine", "All state reset after stop")
    }

    override fun pause() {
        Log.d("TTSEngine", "Pause called")
        if (exoPlayer?.isPlaying == true) {
            Log.d("TTSEngine", "Pausing media player")
            isPausedState = true
            exoPlayer?.pause()
            updateJob?.cancel()
        } else {
            Log.w("TTSEngine", "Cannot pause - media player not playing")
        }
    }

    override fun resume() {
        Log.d("TTSEngine", "Resume called")
        if (isPausedState && exoPlayer != null) {
            Log.d("TTSEngine", "Resuming media player")
            isPausedState = false
            exoPlayer?.play()  //here if it's some of part left it will resume from that part
        } else {
            Log.w("TTSEngine", "Cannot resume - invalid state")
        }
    }

    override fun isPlaying(): Boolean {
        return exoPlayer?.isPlaying == true && !isPausedState
    }

    override fun isPaused(): Boolean {
        return isPausedState
    }

    override fun release() {
        exoPlayer?.release()
        exoPlayer = null

        // Cleanup all files including cache
        audioCache.values.forEach { it.delete() }
        audioCache.clear()

        currentPlayingFile?.delete()
        currentPlayingFile = null

        cleanupHighlighting()
        isPlaybackActive = false
        Log.d("TTSEngine", "TTS completely released")
    }

    // Keep your existing helper methods
    private fun findWordEnd(text: String, position: Int): Int {
        var end = position.coerceIn(0, text.length - 1)
        while (end < text.length - 1 && !text[end + 1].isWhitespace()) {
            end++
        }
        return end
    }

    private fun findWordStart(text: String, position: Int): Int {
        var start = position.coerceIn(0, text.length - 1)
        while (start > 0 && !text[start - 1].isWhitespace()) {
            start--
        }
        return start
    }

    private fun findWordStartInSentence(sentence: String, wordIndex: Int): Int {
        val words = sentence.split(" ")
        var position = 0
        for (i in 0 until wordIndex) {
            position += words[i].length + 1 // +1 for space
        }
        return position
    }

    private fun findWordEndInSentence(sentence: String, wordIndex: Int): Int {
        val words = sentence.split(" ")
        var position = 0
        for (i in 0..wordIndex) {
            position += words[i].length + (if (i < wordIndex) 1 else 0) // Add space only between words
        }
        return position
    }
}