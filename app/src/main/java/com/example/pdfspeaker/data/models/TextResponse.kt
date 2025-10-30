package com.example.pdfspeaker.data.models

import android.graphics.Point
import android.graphics.Rect
import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class TextResponse(
    val text: String,
    val textBlock: List<TextBlock>
) : Parcelable

@Keep
@Parcelize
data class TextBlock(
    val text: String,
    val cornerPoints: Array<out Point?>?,
    val boundingBox: Rect?= null,
    val lines: List<BlockLine>? = null,
    val recognizedLanguage: String
) : Parcelable

@Keep
@Parcelize
data class BlockLine(
    val text: String,
    val cornerPoints: List<Point>,
    val blockFrame: Rect,
    val elements: List<TextBlockElement>,
    val angle: Float,
    val confidence: Float,
    val recognizedLanguage: String

) : Parcelable

@Keep
@Parcelize
data class TextBlockElement(
    val text: String,
    val cornerPoints: List<Point>,
    val blockFrame: Rect,
    val angle: Float,
    val confidence: Float,
    val recognizedLanguage: String
) : Parcelable
