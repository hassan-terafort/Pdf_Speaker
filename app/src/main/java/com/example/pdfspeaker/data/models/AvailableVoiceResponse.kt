package com.example.pdfspeaker.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class AvailableVoiceResponse(
    val voices: List<VoiceData>
): Parcelable