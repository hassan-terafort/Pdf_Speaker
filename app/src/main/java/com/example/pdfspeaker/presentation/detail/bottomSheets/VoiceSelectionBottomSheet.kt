package com.example.pdfspeaker.presentation.detail.bottomSheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pdfspeaker.presentation.common.CustomIconButton
import com.example.pdfspeaker.R
import com.example.pdfspeaker.data.models.Voice
import com.example.pdfspeaker.ui.theme.DarkYellow
import com.example.pdfspeaker.ui.theme.PdfSpeakerTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSelectionBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onVoiceClick: (Voice) -> Unit,
    availableVoices: List<Voice>,
    selectedVoice: Int,
) {


    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = sheetState, content = {

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.Top)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        "Select Voice",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onDismiss) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.4f)
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    items(availableVoices.distinctBy { it.id }, key = { it.id }) { voice ->
                        val border = if (voice.id == selectedVoice) {
                            Modifier.border(
                                1.5.dp,
                                shape = RoundedCornerShape(16.dp),
                                color = DarkYellow
                            )
                        } else Modifier.border(
                            0.dp,
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent
                        )


                        AvailableVoiceModel(
                            modifier = border,
                            voice = voice,
                            onVoiceClick = {
                                onVoiceClick(voice)
                            })

                    }

                }

            }
        }, properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = true
        )
    )

}

@Composable
fun AvailableVoiceModel(modifier: Modifier, onVoiceClick: () -> Unit, voice: Voice) {

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(16.dp),
                clip = true,
                ambientColor = DarkYellow,
                spotColor = DarkYellow
            )
            .clickable(
                enabled = true,
                onClick = onVoiceClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = DarkYellow)
            )
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)

            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.Start)
    ) {

        CustomIconButton(
            modifier = Modifier.clip(CircleShape),
            drawableRes = R.drawable.ic_voice
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = voice.name ?: "Author", fontSize = 18.sp)

            voice.ssmlGender?.let { Text(it.name ?: "Unknown", fontSize = 13.sp) }

        }
        Column(
            modifier = Modifier,
            verticalArrangement = Arrangement.Center
        ) {

            Text(voice.voiceType?.name ?: "Standard", fontSize = 13.sp)
            Text(voice.languageCodes?.first() ?: "En", fontSize = 15.sp)

        }


    }

}

@PreviewLightDark
@Composable
fun PreviewCustom(modifier: Modifier = Modifier) {

    PdfSpeakerTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {


//            AvailableVoiceModel(modifier, onVoiceClick)
//            AvailableVoiceModel(
//                modifier.border(
//                    1.dp,
//                    shape = RoundedCornerShape(16.dp),
//                    color = DarkYellow
//                ),
//                onVoiceClick
//            )
        }
    }
}