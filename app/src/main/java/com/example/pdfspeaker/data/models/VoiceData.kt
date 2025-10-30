package com.example.pdfspeaker.data.models

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class VoiceData(
    val languageCodes: List<String>,
    val name: String,
    val naturalSampleRateHertz: Int,
    val ssmlGender: String
): Parcelable