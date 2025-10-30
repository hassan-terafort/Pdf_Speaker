package com.example.pdfspeaker.data.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class TTSRequest(
    val input: Input,
    val voice: RequestVoice,
    val audioConfig: AudioConfig
):Parcelable


