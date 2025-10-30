package com.example.pdfspeaker.data.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class Input(
    val text: String
): Parcelable
