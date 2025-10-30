package com.example.pdfspeaker.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pdfspeaker.presentation.TTSUIState
import com.example.pdfspeaker.presentation.TTSViewModel
import com.example.pdfspeaker.presentation.common.HomeCategoryItem
import com.example.pdfspeaker.presentation.home.bottomsheets.UploadImportSheet
import com.example.pdfspeaker.ui.theme.DarkYellow
import com.example.pdfspeaker.ui.theme.Yellow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TTSViewModel,
    onChangeBottomSheetType:(BottomSheetType)-> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
    ) {

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .height(300.dp)
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(colors = listOf(Yellow.copy(0.15f), DarkYellow)),
                )
        ){}

        Column(
            modifier = Modifier
                .padding(top = 280.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .fillMaxSize().verticalScroll(state = rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
                .padding(
                    16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                "What do you want to listen today?",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )

            HomeCategoryItem(
                modifier = Modifier,
                title = "Document",
                description = "Upload files from Drive or device",
                imageVector = Icons.Filled.MailOutline,
                onClick = {onChangeBottomSheetType(BottomSheetType.UploadImport)}
            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Scan Text",
                description = "Scanned documents or images",
                imageVector = Icons.Filled.Search,
                onClick = {onChangeBottomSheetType(BottomSheetType.ScanDocument)}
            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Web Link",
                description = "Convert URLs to audio",
                imageVector = Icons.Filled.ShoppingCart,
                onClick = {onChangeBottomSheetType(BottomSheetType.WebLink)}

            )
            HomeCategoryItem(
                modifier = Modifier,
                title = "Type or Paste Text",
                description = "input or paste text to listen",
                imageVector = Icons.Filled.Edit,
                onClick = {onChangeBottomSheetType(BottomSheetType.InputPaste)}

            )
        }


    }


}

sealed class BottomSheetType {
    object None : BottomSheetType()
    object UploadImport : BottomSheetType()
    object ScanDocument : BottomSheetType()
    object WebLink : BottomSheetType()
    object InputPaste : BottomSheetType()
    object All : BottomSheetType()
}

@Composable
fun FullTextWithHighlighting(
    uiState: TTSUIState,
    originalText: String,
    modifier: Modifier = Modifier
) {
    val annotatedString =
        remember(uiState.currentSentence, uiState.currentWord, uiState.currentWordIndex) {
            createFullTextAnnotatedString(uiState, originalText)
        }

    SelectionContainer {
//        ScrollView(modifier = modifier) {
//            Text(
//                text = annotatedString,
//                modifier = Modifier.padding(8.dp),
//                fontSize = 18.sp,
//                lineHeight = 28.sp
//            )
//        }
    }
}

private fun createFullTextAnnotatedString(
    uiState: TTSUIState,
    originalText: String
): AnnotatedString {
    return buildAnnotatedString {
        append(originalText)

        // Highlight current sentence in the full text
        if (uiState.currentSentence.isNotEmpty()) {
            val sentenceStart = originalText.indexOf(uiState.currentSentence)
            if (sentenceStart != -1) {
                val sentenceEnd = sentenceStart + uiState.currentSentence.length

                addStyle(
                    style = SpanStyle(
                        background = Color(0xFFE8F5E8)
                    ),
                    start = sentenceStart,
                    end = sentenceEnd
                )

                // Highlight current word within the sentence
                if (uiState.currentWord.isNotEmpty() && uiState.currentWordIndex != -1) {
                    val wordStartInSentence =
                        findWordStartInSentence(uiState.currentSentence, uiState.currentWordIndex)
                    val wordEndInSentence =
                        findWordEndInSentence(uiState.currentSentence, uiState.currentWordIndex)

                    val wordStartInFullText = sentenceStart + wordStartInSentence
                    val wordEndInFullText = sentenceStart + wordEndInSentence

                    addStyle(
                        style = SpanStyle(
                            background = Color.Yellow,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        ),
                        start = wordStartInFullText,
                        end = wordEndInFullText
                    )
                }
            }
        }
    }
}

private fun findWordStartInSentence(sentence: String, wordIndex: Int): Int {
    val words = sentence.split(" ")
    var position = 0
    for (i in 0 until wordIndex) {
        position += words[i].length + 1
    }
    return position
}

private fun findWordEndInSentence(sentence: String, wordIndex: Int): Int {
    val words = sentence.split(" ")
    var position = 0
    for (i in 0..wordIndex) {
        position += words[i].length + (if (i < wordIndex) 1 else 0)
    }
    return position
}

@Composable
fun PlayerControls(
    uiState: TTSUIState,
    onPlayPause: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Replay Button
        IconButton(
            onClick = onReplay,
            enabled = uiState.isPlaying || uiState.isPaused
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Replay",
                tint = if (uiState.isPlaying || uiState.isPaused) Color.Unspecified else Color.Gray
            )
        }

        Spacer(modifier = Modifier.width(32.dp))

        // Play/Pause Button
        IconButton(
            onClick = onPlayPause,
            modifier = Modifier.size(64.dp)
        ) {
            Icon(
                imageVector = if (uiState.isPlaying) Icons.Default.Place else Icons.Default.PlayArrow,
                contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.width(32.dp))

        // Stop Button
        IconButton(
            onClick = onStop,
            enabled = uiState.isPlaying || uiState.isPaused
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Stop",
                tint = if (uiState.isPlaying || uiState.isPaused) Color.Unspecified else Color.Gray
            )
        }
    }
}