package com.example.pdfspeaker.presentation.detail

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.pdfspeaker.R
import com.example.pdfspeaker.data.models.Voice
import com.example.pdfspeaker.presentation.ActionType
import com.example.pdfspeaker.presentation.HighlightingState
import com.example.pdfspeaker.presentation.TTSViewModel
import com.example.pdfspeaker.presentation.common.VideoControls
import com.example.pdfspeaker.presentation.common.highlightCurrentWordWithSentence
import com.example.pdfspeaker.presentation.detail.bottomSheets.VoiceSelectionBottomSheet
import com.example.pdfspeaker.ui.extension.drawTextBlocks
import com.example.pdfspeaker.ui.theme.DarkYellow
import com.example.pdfspeaker.ui.theme.Yellow
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navController: NavController,
    detailViewModel: DetailViewModel,
    ttsViewModel: TTSViewModel
) {


    val imageBitmap = detailViewModel.imageBitmap.collectAsStateWithLifecycle()
    val isProcessing = detailViewModel.isProcessing.collectAsStateWithLifecycle()
    val textBlocks = detailViewModel.textBlocks.collectAsStateWithLifecycle()
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    var bitmapSize by remember { mutableStateOf(IntSize.Zero) }
    val highlightingState by ttsViewModel.highlightingState.collectAsStateWithLifecycle()
    val selectedText = detailViewModel.selectedTextBlock.collectAsStateWithLifecycle()
    val selectedVoice = ttsViewModel.selectedVoice.collectAsStateWithLifecycle()
    val sheetTypeState = detailViewModel.sheetTypeState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false,
        confirmValueChange = {
            it != SheetValue.PartiallyExpanded
        }
    )


    val uiState = ttsViewModel.uiState.collectAsStateWithLifecycle()
    val filteredVoices = ttsViewModel.filteredVoices.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val playerActions = ttsViewModel.playerActions.collectAsStateWithLifecycle(
        initialValue = null,
    )


    LaunchedEffect(playerActions.value) {

        when (playerActions.value?.actionType) {
            ActionType.PLAY -> {

                selectedText.value?.let {
                        ttsViewModel.speakText(it.text)
                }
            }

            ActionType.PAUSE -> {

                ttsViewModel.pause()
            }

            ActionType.REWIND -> {
                ttsViewModel.stop()
            }

            ActionType.FORWARD -> {
            }

            ActionType.PREVIOUS -> {

            }

            ActionType.NEXT -> {

            }

            null -> {

            }
        }
    }

    BackHandler(sheetState.isVisible, onBack = {
        scope.launch {
            sheetState.hide()
        }
    })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(state = rememberScrollState())
            .padding(top = 0.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Absolute.SpaceBetween
        ) {
            FilledIconButton(
                shape = CircleShape,
                modifier = Modifier.size(30.dp),
                onClick = {
                    navController.popBackStack()
                },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    modifier = Modifier.size(18.dp),
                    contentDescription = "Back"
                )
            }


            Row(
                modifier = Modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        8.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(text = selectedVoice.value?.name ?: " Select Voice ", fontSize = 16.sp)

                    FilledTonalIconButton(

                        modifier = Modifier.size(30.dp),
                        onClick = {
                            detailViewModel.onSheetChange(DetailViewModel.DetailSheetState.VoiceSelection)

                            scope.launch {
                                sheetState.partialExpand()
                            }
                        },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (selectedVoice.value != null) Yellow.copy(0.1f) else MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.onBackground
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_voice),
                            contentDescription = "voice",
                            tint = if (selectedVoice.value != null) DarkYellow else MaterialTheme.colorScheme.onBackground
                        )
                    }

                }



                FilledTonalIconButton(
                    modifier = Modifier
                        .size(30.dp),
                    onClick = {

                    },
                    enabled = true,
                    shape = RoundedCornerShape(3.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ),

                    ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_scan),
                        contentDescription = "scan Text",
                    )
                }

                FilledTonalIconButton(

                    modifier = Modifier.size(30.dp),
                    onClick = {
                    },
                    shape = RoundedCornerShape(3.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_text),
                        contentDescription = "Back"
                    )
                }



                OutlinedIconButton(
                    modifier = Modifier.size(25.dp),
                    onClick = {
                    },
                    border = BorderStroke(width = 1.dp, color = Color.Black),
                    shape = CircleShape,
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    )
                ) {
                    Icon(painter = painterResource(R.drawable.ic_more), contentDescription = "Back")
                }
            }


        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
                .padding(8.dp)
                .border(1.dp, color = DarkYellow, shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {

            imageBitmap.value?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .onGloballyPositioned { coordinates ->
                            imageSize = coordinates.size
                            bitmapSize = IntSize(it.width, it.height)
                        }
                        .pointerInput(imageBitmap, textBlocks) {

                            detectTapGestures { offset ->
                                imageBitmap.let { bitmap ->

                                    val clickedBlock = detailViewModel.findClickedTextBlock(
                                        x = offset.x,
                                        y = offset.y,
                                        imageSize = imageSize,
                                        bitmapSize = bitmapSize,
                                    )

                                    clickedBlock?.let { textBlock ->
                                        detailViewModel.selectTextBlock(
                                            textBlock
                                        )
                                    }

                                    Log.d(
                                        "ClickDetection",
                                        "Clicked: ${clickedBlock?.text?.take(20)}"
                                    )
                                }
                            }


                        }
                        .drawWithContent(onDraw = {
                            //first draw the original image content
                            drawContent()

                            if (textBlocks.value.isNotEmpty()) {
                                drawTextBlocks(
                                    textBlocks = textBlocks.value,
                                    selectedTextBLock = selectedText.value,
                                    bitmapSize = bitmapSize
                                )
                            }
                        }),
                )
            }

            if (isProcessing.value) {
                CircularProgressIndicator(
                    color = Color.Black,
                    strokeWidth = 1.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(30.dp)
                )
            }

            IconButton(
                modifier = Modifier
                    .padding(bottom = 16.dp, end = 16.dp)
                    .size(30.dp)
                    .align(Alignment.BottomEnd),
                onClick = { detailViewModel.rotateImage() },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground
                )
            ) {

                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Rotate",
                    modifier = Modifier.rotate(10f)
                )
            }
        }



        selectedText.value?.let {
            TTSHighlightedText(
                text = it.text,
                highlightingState = highlightingState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = 100.dp,
                        max = 150.dp
                    )
                    .verticalScroll(rememberScrollState())
            )

            VideoControls(
                uiState = uiState.value,
                onPlay = {
                    ttsViewModel.speakText(it.text)
                },
                onPause = {
                    ttsViewModel.pause()
                },
                onResume = {
                    ttsViewModel.resume()
                },
                onStop = {
                    ttsViewModel.stop()
                },
            )

        }


    }

    when (sheetTypeState.value) {

        DetailViewModel.DetailSheetState.TextSelection -> {
            Toast.makeText(navController.context, "Not Implemented", Toast.LENGTH_SHORT).show()
        }

        DetailViewModel.DetailSheetState.VoiceSelection -> {

            VoiceSelectionBottomSheet(
                sheetState = sheetState,
                onDismiss = {

                    scope.launch {
                        sheetState.hide()
                    }
                    detailViewModel.onSheetChange(DetailViewModel.DetailSheetState.None)

                },
                onVoiceClick = { voice ->
                    ttsViewModel.selectVoice(voice = voice)
                },
                availableVoices = filteredVoices.value.ifEmpty { emptyList<Voice>() },
                selectedVoice = selectedVoice.value?.id ?: -2
            )
        }

        else -> {

        }
    }


}


@Composable
fun TTSHighlightedText(
    text: String,
    highlightingState: HighlightingState,
    modifier: Modifier = Modifier
) {
    val highlightedText = remember(
        text,
        highlightingState.sentence,
        highlightingState.currentWord,
        highlightingState.wordIndex
    ) {
        if (highlightingState.sentence.isNotEmpty()) {
            highlightCurrentWordWithSentence(
                originalText = text,
                sentence = highlightingState.sentence,
                currentWord = highlightingState.currentWord,
                wordIndex = highlightingState.wordIndex
            )
        } else {
            AnnotatedString(text)
        }
    }

    SelectionContainer {
        Text(
            text = highlightedText,
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

