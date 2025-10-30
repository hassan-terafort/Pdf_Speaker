package com.example.pdfspeaker.data.models

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class AudioConfig(
    val audioEncoding : String = "MP3",
    val speakingRate: Double = 1.0,
    val pitch : Double = 0.0,
    val volumeGainDb: Double = 0.0
): Parcelable
