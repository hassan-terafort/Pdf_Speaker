package com.example.pdfspeaker.presentation.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle


fun highlightCurrentWordWithSentence(
    originalText: String,
    sentence: String,
    currentWord: String,
    wordIndex: Int,
): AnnotatedString {
    return buildAnnotatedString {
        val words = sentence.split(" ").filter { it.isNotBlank() }

        // First, highlight the entire sentence with gray background
        withStyle(
            style = SpanStyle(
                background = Color.Gray.copy(alpha = 0.2f)
            )
        ) {
            // Then highlight individual words
            words.forEachIndexed { index, word ->
                val wordWithSpace = if (index < words.size - 1) "$word " else word

                if (index == wordIndex && currentWord.isNotEmpty()) {
                    // Highlight current word with yellow
                    withStyle(
                        style = SpanStyle(
                            background = Color.Yellow,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(wordWithSpace)
                    }
                } else {
                    // Regular words in the sentence
                    append(wordWithSpace)
                }
            }
        }

    }
}