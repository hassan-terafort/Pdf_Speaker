package com.example.pdfspeaker.ui.extension

import android.graphics.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.pdfspeaker.data.models.TextBlock
import kotlin.collections.forEach


 fun DrawScope.drawTextBlocks(
    textBlocks: List<TextBlock>,
    selectedTextBLock: TextBlock?,
    bitmapSize: IntSize,
) {
    val scaleX = size.width / bitmapSize.width
    val scaleY = size.height / bitmapSize.height
    val scale = minOf(scaleX, scaleY)

    val offsetX = (size.width - bitmapSize.width * scale) / 2
    val offsetY = (size.height - bitmapSize.height * scale) / 2


    textBlocks.forEach { block ->
        block.boundingBox?.let { rect ->
            val screenRect = Rect(
                /* left = */ (rect.left * scale + offsetX).toInt(),
                /* top = */ (rect.top * scale + offsetY).toInt(),
                /* right = */ (rect.right * scale + offsetX).toInt(),
                /* bottom = */ (rect.bottom * scale + offsetY).toInt()
            )


            // Draw bounding box

            val (color, strokeWidth) = if (block == selectedTextBLock) Pair(
                Color.Red.copy(0.7f),
                3.dp.toPx()
            ) else Pair(Color.Green.copy(0.7f), 2.dp.toPx())
            drawRect(
                color = color,
                topLeft = Offset(screenRect.left.toFloat(), screenRect.top.toFloat()),
                size = Size(
                    width = screenRect.width().toFloat(),
                    height = screenRect.height().toFloat()
                ),
                style = Stroke(width = strokeWidth),
            )

        }
    }


}
