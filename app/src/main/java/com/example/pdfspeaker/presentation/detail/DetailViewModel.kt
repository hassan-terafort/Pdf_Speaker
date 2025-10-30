package com.example.pdfspeaker.presentation.detail

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pdfspeaker.data.models.AudioConfig
import com.example.pdfspeaker.data.models.Input
import com.example.pdfspeaker.data.models.RequestVoice
import com.example.pdfspeaker.data.models.TTSRequest
import com.example.pdfspeaker.data.models.TextBlock
import com.example.pdfspeaker.data.models.Voice
import com.example.pdfspeaker.data.models.VoiceType
import com.example.pdfspeaker.data.remote.CloudTTSApi
import com.example.pdfspeaker.ui.extension.rotate
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val cloudTTSApi: CloudTTSApi
) : ViewModel() {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    // State Flows for UI
    private val _imageBitmap = MutableStateFlow<Bitmap?>(null)
    val imageBitmap: StateFlow<Bitmap?> = _imageBitmap.asStateFlow()

    private val _textBlocks = MutableStateFlow<List<TextBlock>>(emptyList())
    val textBlocks: StateFlow<List<TextBlock>> = _textBlocks.asStateFlow()

    private val _sheetTypeState = MutableStateFlow<DetailSheetState>(DetailSheetState.None)
    val sheetTypeState = _sheetTypeState.asStateFlow()
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _selectedTextBlock = MutableStateFlow<TextBlock?>(null)
    val selectedTextBlock: StateFlow<TextBlock?> = _selectedTextBlock.asStateFlow()


//    fun request() {
//        viewModelScope.launch {
//
//            val voice = selectedVoice.value?.let {
//
//                if (it.voiceType == VoiceType.CHIRP3_HD) {
//                    RequestVoice(
//                        languageCode = selectedVoice.value!!.languageCodes?.first() ?: "en",
//                        ssmlGender = selectedVoice.value!!.ssmlGender,
//                        name = "${it.languageCodes?.first()}-Chirp3-HD-${it.name}"
//                    )
//                } else {
//                    RequestVoice(
//                        languageCode = selectedVoice.value!!.languageCodes?.first() ?: "en",
//                        ssmlGender = selectedVoice.value!!.ssmlGender,
//                        name = it.name,
//                    )
//
//                }
//            }
//
//            val ttsRequest = TTSRequest(
//                input = Input(text = selectedTextBlock.value!!.text),
//                voice = voice!!,
//                audioConfig = AudioConfig()
//            )
//
//            try {
//                val response = cloudTTSApi.synthesizeSpeech(request = ttsRequest)
//
//                if (response.audioContent.isNotEmpty()) {
//                    Log.d("DetailViewModel", "${response.audioContent}")
//                }
//
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//
//
//        }
//    }

    // Cache for rotation
    private var cachedTextBlocks: List<TextBlock> = emptyList()


    fun setImageBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _imageBitmap.value = bitmap
            Log.d("DetailViewModel", "First")
            processImageWithMLKit(bitmap)


        }
    }

    fun rotateImage() {
        if (_isProcessing.value) return

        val currentBitmap = _imageBitmap.value
        if (currentBitmap != null) {
            _isProcessing.value = true
            viewModelScope.launch {
                try {
                    val rotatedBitmap = currentBitmap.rotate(90f)
                    _imageBitmap.value = rotatedBitmap
                    _textBlocks.value = emptyList()
                    _selectedTextBlock.value = null

                    // Reprocess rotated image
                    processImageWithMLKit(rotatedBitmap)
                } catch (e: Exception) {
                    _isProcessing.value = false
                }
            }
        }
    }

    fun onSheetChange(sheetState: DetailSheetState) {
        viewModelScope.launch {
            _sheetTypeState.emit(sheetState)

        }
    }

    fun selectTextBlock(textBlock: TextBlock) {
        _selectedTextBlock.value = textBlock
    }

    fun clearSelection() {
        _selectedTextBlock.value = null
    }

    private fun processImageWithMLKit(bitmap: Bitmap) {
        _isProcessing.value = true

        Log.d("DetailViewModel", "ImageKit Started")
        viewModelScope.launch {
            try {
                val image = InputImage.fromBitmap(bitmap, 0)

                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        Log.d("DetailViewModel", "ImageKit onSucess")
                        Log.d("DetailViewModel", "ImageKit Vision text ${visionText.text}")

                        val blocks = visionText.textBlocks.map { block ->
                            TextBlock(
                                text = block.text,
                                cornerPoints = block.cornerPoints,
                                boundingBox = block.boundingBox!!,
                                recognizedLanguage = block.recognizedLanguage
                            )
                        }

                        Log.d("DetailViewModel", "ImageKit Block Size ${blocks.size}")
                        _textBlocks.value = blocks
                        cachedTextBlocks = blocks
                        _isProcessing.value = false

                    }
                    .addOnFailureListener { exception ->
                        _isProcessing.value = false
                        // Handle error
                        Log.d("DetailViewModel", "ImageKit onFailed")

                    }
            } catch (e: Exception) {
                _isProcessing.value = false
            }
        }
    }

    // For configuration changes, restore state
    fun restoreState(bitmap: Bitmap?, blocks: List<TextBlock>) {
        if (bitmap != null) {
            _imageBitmap.value = bitmap
        }
        _textBlocks.value = blocks
        cachedTextBlocks = blocks
    }

    override fun onCleared() {
        super.onCleared()

        // Clean up if needed
    }

    private fun convertScreenToImageCoordinates(
        screenX: Float, screenY: Float,
        imageSize: IntSize, bitmapSize: IntSize
    ): Pair<Float, Float> {
        val scaleX = imageSize.width.toFloat() / bitmapSize.width
        val scaleY = imageSize.height.toFloat() / bitmapSize.height
        val scale = minOf(scaleX, scaleY)

        val offsetX = (imageSize.width - bitmapSize.width * scale) / 2
        val offsetY = (imageSize.height - bitmapSize.height * scale) / 2

        val imageX = (screenX - offsetX) / scale
        val imageY = (screenY - offsetY) / scale

        return Pair(imageX, imageY)
    }

    fun findClickedTextBlock(
        x: Float,
        y: Float,
        imageSize: IntSize,
        bitmapSize: IntSize
    ): TextBlock? {
        val (imageX, imageY) = convertScreenToImageCoordinates(x, y, imageSize, bitmapSize)
        return textBlocks.value.firstOrNull { block ->
            block.boundingBox?.let { rect ->
                val contains = rect.contains(imageX.toInt(), imageY.toInt())
                if (contains) {
                    Log.d("DetailViewModel", "Found match: ${block.text.take(20)}...")
                    Log.d("DetailViewModel", "Bounding box: $rect")
                }
                contains
            } ?: false
        }
    }

    sealed class DetailSheetState {
        object VoiceSelection : DetailSheetState()
        object TextSelection : DetailSheetState()
        object None : DetailSheetState()
    }

}





